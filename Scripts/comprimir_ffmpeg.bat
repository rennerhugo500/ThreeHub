@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1

set "entrada=%~1"
set "saida=%~2"
set "crf=%~3"
set "threads=%~4"

if "!entrada!"=="" (
    echo [ERRO] Nenhum arquivo de entrada informado.
    exit /b 1
)
if "!saida!"=="" (
    echo [ERRO] Nenhum arquivo de saida informado.
    exit /b 1
)
if not exist "!entrada!" (
    echo [ERRO] Arquivo de entrada nao encontrado: !entrada!
    exit /b 1
)
if "!crf!"=="" set "crf=28"
if "!threads!"=="" set "threads=4"

echo Entrada : "!entrada!"
echo Saida   : "!saida!"
echo Codec   : libx265 (CRF !crf!), audio AAC 128k
echo Threads : !threads! (0 = automatico/todos os nucleos)
echo.
echo Convertendo, aguarde...

set "X265PARAMS=pools=!threads!"
if "!threads!"=="0" set "X265PARAMS=pools=*"

ffmpeg -y -i "!entrada!" -c:v libx265 -crf !crf! -x265-params "!X265PARAMS!" -c:a aac -b:a 128k "!saida!"

if %ERRORLEVEL% NEQ 0 (
    echo [ERRO] ffmpeg terminou com codigo %ERRORLEVEL%
    exit /b %ERRORLEVEL%
)

echo Conversao concluida com sucesso.
exit /b 0
