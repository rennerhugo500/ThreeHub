@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1

set "SCRIPT_DIR=%~dp0"
set "ENTRADA=%~1"
set "PASTA_SAIDA=%~2"
set "TAM=%~3"
set "FONTE=%~4"

if "!ENTRADA!"=="" (
    echo [ERRO] Nenhum arquivo .txt informado.
    exit /b 1
)
if not exist "!ENTRADA!" (
    echo [ERRO] Arquivo nao encontrado: !ENTRADA!
    exit /b 1
)

for %%F in ("!ENTRADA!") do (
    set "ENTRADA=%%~fF"
    set "NOME=%%~nF"
    set "PASTA_ENTRADA=%%~dpF"
)

where python >nul 2>nul
if errorlevel 1 (
    echo [ERRO] Python nao encontrado no PATH.
    exit /b 1
)
python -c "import fpdf" >nul 2>nul
if errorlevel 1 (
    echo [ERRO] fpdf2 nao encontrado. Instale com: pip install fpdf2
    exit /b 1
)
if not exist "!SCRIPT_DIR!txt_para_pdf.py" (
    echo [ERRO] txt_para_pdf.py nao encontrado ao lado deste .bat: !SCRIPT_DIR!
    exit /b 1
)

if "!TAM!"=="" set "TAM=11"
if "!FONTE!"=="" set "FONTE=1"

if "!PASTA_SAIDA!"=="" set "PASTA_SAIDA=!PASTA_ENTRADA!"
if "!PASTA_SAIDA:~-1!"=="\" set "PASTA_SAIDA=!PASTA_SAIDA:~0,-1!"
if not exist "!PASTA_SAIDA!\" (
    echo [AVISO] Pasta de saida nao encontrada. Criando: !PASTA_SAIDA!
    mkdir "!PASTA_SAIDA!" >nul 2>&1
    if errorlevel 1 (
        echo [ERRO] Nao foi possivel criar a pasta de saida.
        exit /b 1
    )
)
set "PDF_FINAL=!PASTA_SAIDA!\!NOME!.pdf"

echo Arquivo : !ENTRADA!
echo Saida   : !PDF_FINAL!
echo Fonte   : tamanho !TAM!, opcao !FONTE!
if exist "!PDF_FINAL!" echo [AVISO] Ja existe um PDF com esse nome; sera sobrescrito.
echo.
echo Convertendo, aguarde...

set "PYTHONIOENCODING=utf-8"
python "!SCRIPT_DIR!txt_para_pdf.py" "!ENTRADA!" "!PDF_FINAL!" "!TAM!" "!FONTE!"
if errorlevel 1 (
    echo [ERRO] A conversao falhou.
    exit /b 1
)
exit /b 0
