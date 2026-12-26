@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1
 
set "TOTAL_PASTAS=0"
 
:parse_args
if "%~1"=="" goto fim_parse
if "%~1"=="--saida--" goto pegar_saida
set /a TOTAL_PASTAS+=1
set "PASTA_!TOTAL_PASTAS!=%~1"
shift
goto parse_args
 
:pegar_saida
shift
set "PASTA_SAIDA=%~1"
shift
set "OPCAO_QUAL=%~1"
 
:fim_parse
 
if !TOTAL_PASTAS! EQU 0 (
    echo [ERRO] Nenhuma pasta de imagens informada.
    exit /b 1
)
 
if not "!PASTA_SAIDA!"=="" (
    if "!PASTA_SAIDA:~-1!"=="\" set "PASTA_SAIDA=!PASTA_SAIDA:~0,-1!"
    if not exist "!PASTA_SAIDA!\" (
        echo [AVISO] Pasta de saida nao encontrada. Criando: !PASTA_SAIDA!
        mkdir "!PASTA_SAIDA!" >nul 2>&1
        if errorlevel 1 (
            echo [ERRO] Nao foi possivel criar a pasta de saida.
            exit /b 1
        )
    )
)
 
if "!OPCAO_QUAL!"=="" set "OPCAO_QUAL=2"
if "!OPCAO_QUAL!"=="1" ( set "IM_QUALITY=95" & set "IM_DENSITY=150" & set "DESC_QUAL=Alta" )
if "!OPCAO_QUAL!"=="2" ( set "IM_QUALITY=80" & set "IM_DENSITY=120" & set "DESC_QUAL=Media" )
if "!OPCAO_QUAL!"=="3" ( set "IM_QUALITY=60" & set "IM_DENSITY=96"  & set "DESC_QUAL=Baixa" )
if not defined DESC_QUAL (
    echo [AVISO] Qualidade invalida, usando Media.
    set "IM_QUALITY=80"
    set "IM_DENSITY=120"
    set "DESC_QUAL=Media"
)
 
where magick >nul 2>&1
if errorlevel 1 (
    echo [ERRO] ImageMagick nao encontrado no PATH.
    exit /b 1
)
 
echo Qualidade       : !DESC_QUAL!
echo.
 
set "TOTAL_OK=0"
set "TOTAL_FALHA=0"
 
for /l %%I in (1,1,!TOTAL_PASTAS!) do (
    call :processarPasta "!PASTA_%%I!"
    if errorlevel 1 (
        set /a TOTAL_FALHA+=1
    ) else (
        set /a TOTAL_OK+=1
    )
)
 
echo.
echo ============================================================
echo Pastas processadas: !TOTAL_PASTAS!  ^| OK: !TOTAL_OK!  ^| Falha: !TOTAL_FALHA!
echo ============================================================
 
if !TOTAL_FALHA! GTR 0 exit /b 1
exit /b 0
 
 
:: ============================================================
:: Sub-rotina: processa UMA pasta e gera UM PDF
:: %1 = caminho da pasta de imagens
:: ============================================================
:processarPasta
set "PASTA=%~1"
if "!PASTA:~-1!"=="\" set "PASTA=!PASTA:~0,-1!"
 
if not exist "!PASTA!\" (
    echo [ERRO] Pasta de imagens nao encontrada: !PASTA!
    exit /b 1
)
 
set "DESTINO=!PASTA_SAIDA!"
if "!DESTINO!"=="" set "DESTINO=!PASTA!"
 
for %%D in ("!PASTA!") do set "NOME_PASTA=%%~nxD"
set "NOME_SAIDA=!NOME_PASTA!_comprimido"
set "PDF_FINAL=!DESTINO!\!NOME_SAIDA!.pdf"
 
echo --------------------------------------------------------------
echo Pasta de imagens: !PASTA!
echo Pasta de saida  : !DESTINO!
 
set "CONTADOR=0"
for /f "delims=" %%F in ('dir /b /a-d /on "!PASTA!" 2^>nul') do (
    for %%E in (.jpg .jpeg .png .bmp .tif .tiff .gif .webp) do (
        if /i "%%~xF"=="%%E" (
            set /a CONTADOR+=1
            set "IMG_!CONTADOR!=!PASTA!\%%F"
        )
    )
)
 
if !CONTADOR!==0 (
    echo [ERRO] Nenhuma imagem encontrada em: !PASTA!
    exit /b 1
)
 
echo Imagens encontradas: !CONTADOR!
 
set "TEMP_DIR=%TEMP%\img2pdf_tmp_%RANDOM%"
if exist "!TEMP_DIR!" rd /s /q "!TEMP_DIR!"
mkdir "!TEMP_DIR!"
 
set "ERROS=0"
set "PAGINAS_OK=0"
 
for /l %%I in (1,1,!CONTADOR!) do (
    set "ARQUIVO=!IMG_%%I!"
    for %%E in ("!ARQUIVO!") do set "EXT=%%~xE"
    if "!EXT!"=="" set "EXT=.jpg"
    set "DEST=!TEMP_DIR!\img%%I!EXT!"
    copy "!ARQUIVO!" "!DEST!" >nul 2>&1
    if exist "!DEST!" (
        set /a PAGINAS_OK+=1
    ) else (
        echo [AVISO] Nao foi possivel copiar: !ARQUIVO!
        set /a ERROS+=1
    )
)
 
pushd "!TEMP_DIR!"
if exist lista.txt del lista.txt
for /l %%I in (1,1,!CONTADOR!) do (
    set "ARQUIVO=!IMG_%%I!"
    for %%E in ("!ARQUIVO!") do set "EXT=%%~xE"
    if "!EXT!"=="" set "EXT=.jpg"
    >>lista.txt echo img%%I!EXT![0]
)

echo Gerando PDF, aguarde...
magick -density !IM_DENSITY! @lista.txt -quality !IM_QUALITY! -auto-orient "!PDF_FINAL!"
popd
 
set "TENTATIVAS=0"
:aguardar_pdf
ping -n 2 127.0.0.1 >nul 2>&1
if exist "!PDF_FINAL!" goto pdf_encontrado
set /a TENTATIVAS+=1
if !TENTATIVAS! LSS 10 goto aguardar_pdf
 
echo [ERRO] PDF nao foi gerado.
rd /s /q "!TEMP_DIR!" >nul 2>&1
exit /b 1
 
:pdf_encontrado
for %%F in ("!PDF_FINAL!") do set "TAMANHO=%%~zF"
set /a "TAMANHO_KB=!TAMANHO! / 1024"
echo [OK] !NOME_SAIDA!.pdf  (!TAMANHO_KB! KB, !PAGINAS_OK! pagina^(s^))
if !ERROS! GTR 0 echo [AVISO] !ERROS! imagem^(ns^) ignorada^(s^).
 
rd /s /q "!TEMP_DIR!" >nul 2>&1
exit /b 0
 
