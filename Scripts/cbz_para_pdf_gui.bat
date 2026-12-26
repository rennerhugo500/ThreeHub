@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1

set "SCRIPT_DIR=%~dp0"
set "ENTRADA=%~1"
set "PASTA_SAIDA=%~2"

if "!ENTRADA!"=="" (
    echo [ERRO] Nenhum arquivo informado.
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

set "SZ="
where 7z >nul 2>nul
if not errorlevel 1 set "SZ=7z"
if not defined SZ if exist "C:\Program Files\7-Zip\7z.exe" set "SZ=C:\Program Files\7-Zip\7z.exe"
if not defined SZ if exist "C:\Program Files (x86)\7-Zip\7z.exe" set "SZ=C:\Program Files (x86)\7-Zip\7z.exe"
if not defined SZ (
    echo [ERRO] 7-Zip nao encontrado. Instale com: winget install 7zip.7zip
    exit /b 1
)

where python >nul 2>nul
if errorlevel 1 (
    echo [ERRO] Python nao encontrado no PATH.
    exit /b 1
)
python -c "import img2pdf" >nul 2>nul
if errorlevel 1 (
    echo [ERRO] img2pdf nao encontrado. Instale com: pip install img2pdf
    exit /b 1
)
if not exist "!SCRIPT_DIR!cbz_para_pdf.py" (
    echo [ERRO] cbz_para_pdf.py nao encontrado ao lado deste .bat: !SCRIPT_DIR!
    exit /b 1
)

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
if exist "!PDF_FINAL!" echo [AVISO] Ja existe um PDF com esse nome; sera sobrescrito.
echo.

set "TEMP_DIR=%TEMP%\cbz2pdf_%RANDOM%"
mkdir "!TEMP_DIR!" >nul 2>&1

echo Extraindo, aguarde...
"!SZ!" x "!ENTRADA!" -o"!TEMP_DIR!" -y >nul 2>&1
:: 7-Zip: 0 = OK, 1 = aviso nao fatal, 2+ = erro
if errorlevel 2 (
    echo [ERRO] Falha ao extrair: !ENTRADA!
    rd /s /q "!TEMP_DIR!" >nul 2>&1
    exit /b 1
)

set "PYTHONIOENCODING=utf-8"
python "!SCRIPT_DIR!cbz_para_pdf.py" "!TEMP_DIR!" "!PDF_FINAL!"
set "RESULTADO=!errorlevel!"

rd /s /q "!TEMP_DIR!" >nul 2>&1

if not "!RESULTADO!"=="0" (
    echo [ERRO] A conversao falhou.
    exit /b 1
)
exit /b 0
 
