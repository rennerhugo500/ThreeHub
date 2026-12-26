@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1

set "ENTRADA=%~1"
set "PASTA_BASE=%~2"
set "OPC_FMT=%~3"
set "DPI=%~4"

if "!ENTRADA!"=="" (
    echo [ERRO] Nenhum arquivo PDF informado.
    exit /b 1
)
if not exist "!ENTRADA!" (
    echo [ERRO] Arquivo nao encontrado: !ENTRADA!
    exit /b 1
)

for %%F in ("!ENTRADA!") do (
    set "ENTRADA=%%~fF"
    set "NOME=%%~nF"
    set "PASTA_PDF=%%~dpF"
    set "EXT_PDF=%%~xF"
)
if /I not "!EXT_PDF!"==".pdf" (
    echo [ERRO] O arquivo informado nao e um PDF: !ENTRADA!
    exit /b 1
)

set "GS="
where gswin64c >nul 2>nul
if not errorlevel 1 set "GS=gswin64c"
if not defined GS (
    where gs >nul 2>nul
    if not errorlevel 1 set "GS=gs"
)
if not defined GS (
    echo [ERRO] Ghostscript nao encontrado no PATH.
    exit /b 1
)

if "!OPC_FMT!"=="" set "OPC_FMT=1"
set "DEVICE=png16m"
set "EXT=png"
set "EXTRA="
if "!OPC_FMT!"=="2" (
    set "DEVICE=jpeg"
    set "EXT=jpg"
    set "EXTRA=-dJPEGQ=90"
)
if not "!OPC_FMT!"=="1" if not "!OPC_FMT!"=="2" echo [AVISO] Formato invalido, usando PNG.

if "!DPI!"=="" set "DPI=150"
set "NAO_NUM="
for /f "delims=0123456789" %%X in ("!DPI!") do set "NAO_NUM=1"
if defined NAO_NUM (
    echo [AVISO] DPI invalido, usando 150.
    set "DPI=150"
)
if !DPI! LSS 10 (
    echo [AVISO] DPI muito baixo, usando 10.
    set "DPI=10"
)
if !DPI! GTR 1200 (
    echo [AVISO] DPI muito alto, usando 1200.
    set "DPI=1200"
)

if "!PASTA_BASE!"=="" (
    set "SAIDA=!PASTA_PDF!!NOME!_paginas"
) else (
    if "!PASTA_BASE:~-1!"=="\" set "PASTA_BASE=!PASTA_BASE:~0,-1!"
    set "SAIDA=!PASTA_BASE!\!NOME!_paginas"
)
if not exist "!SAIDA!\" (
    mkdir "!SAIDA!" >nul 2>&1
    if errorlevel 1 (
        echo [ERRO] Nao foi possivel criar a pasta de saida: !SAIDA!
        exit /b 1
    )
)

set "ANTIGAS=0"
for %%F in ("!SAIDA!\!NOME!_????.!EXT!") do set /a ANTIGAS+=1
if !ANTIGAS! GTR 0 (
    echo [AVISO] Removendo !ANTIGAS! imagem^(ns^) antiga^(s^) de uma conversao anterior.
    del /q "!SAIDA!\!NOME!_????.!EXT!" >nul 2>&1
)

set "TOTAL="
set "PDF_PS=!ENTRADA:\=/!"
for /f %%N in ('!GS! -q -dNODISPLAY -dNOSAFER -c "(!PDF_PS!) (r) file runpdfbegin pdfpagecount = quit" 2^>nul') do set "TOTAL=%%N"
if not defined TOTAL set "TOTAL=?"

echo Arquivo : !ENTRADA!
echo Paginas : !TOTAL!
echo Formato : !EXT!  ^(!DPI! DPI^)
echo Saida   : !SAIDA!
echo.
echo Convertendo, aguarde...

!GS! -dBATCH -dNOPAUSE -dQUIET -sDEVICE=!DEVICE! -r!DPI! -dTextAlphaBits=4 -dGraphicsAlphaBits=4 !EXTRA! -sOutputFile="!SAIDA!\!NOME!_%%04d.!EXT!" "!ENTRADA!"
if errorlevel 1 (
    echo [ERRO] O Ghostscript falhou ao converter: !ENTRADA!
    exit /b 1
)

set "GERADAS=0"
for %%F in ("!SAIDA!\!NOME!_????.!EXT!") do set /a GERADAS+=1

if !GERADAS! EQU 0 (
    echo [ERRO] Nenhuma imagem foi gerada.
    exit /b 1
)

if "!TOTAL!"=="?" (
    echo [OK] !GERADAS! imagem^(ns^) gerada^(s^) em: !SAIDA!
    exit /b 0
)

if !GERADAS! EQU !TOTAL! (
    echo [OK] !GERADAS! pagina^(s^) -^> !GERADAS! imagem^(ns^)  ^(1:1^)  em: !SAIDA!
    exit /b 0
)

echo [AVISO] Paginas no PDF: !TOTAL!  ^|  Imagens geradas: !GERADAS!
exit /b 1
 
