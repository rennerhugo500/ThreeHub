@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1
 
set "TOTAL_ARQS=0"
set "TOTAL_GRUPOS=1"
 
:parse_args
if "%~1"=="" goto fim_parse
if /I "%~1"=="--saida--" goto pegar_saida
set /a TOTAL_ARQS+=1
set "FILE_!TOTAL_ARQS!=%~1"
set "GRUPO_!TOTAL_ARQS!=!TOTAL_GRUPOS!"
shift
goto parse_args
 
:pegar_saida
shift
set "SAIDA_!TOTAL_GRUPOS!=%~1"
shift
if /I "%~1"=="--grupo--" goto proximo_grupo
goto parse_args
 
:proximo_grupo
shift
set /a TOTAL_GRUPOS+=1
goto parse_args
 
:fim_parse
 
if !TOTAL_ARQS! EQU 0 (
    echo [ERRO] Nenhum PDF de entrada informado.
    exit /b 1
)
 
where gswin64c >nul 2>nul
if not errorlevel 1 (
    set "gs=gswin64c"
) else (
    where gs >nul 2>nul
    if not errorlevel 1 (
        set "gs=gs"
    ) else (
        echo [ERRO] Ghostscript nao encontrado no PATH.
        exit /b 1
    )
)
 
set "TOTAL_OK=0"
set "TOTAL_FALHA=0"
 
for /l %%G in (1,1,!TOTAL_GRUPOS!) do (
    call :processarGrupo %%G
    if errorlevel 1 (
        set /a TOTAL_FALHA+=1
    ) else (
        set /a TOTAL_OK+=1
    )
)
 
echo.
echo ============================================================
echo Grupos processados: !TOTAL_GRUPOS!  ^| OK: !TOTAL_OK!  ^| Falha: !TOTAL_FALHA!
echo ============================================================
 
if !TOTAL_FALHA! GTR 0 exit /b 1
exit /b 0
 
:processarGrupo
set "G=%~1"
set "SAIDA=!SAIDA_%G%!"
 
if "!SAIDA!"=="" (
    echo [ERRO] Grupo %G%: nenhum arquivo de saida informado.
    exit /b 1
)
if not "!SAIDA:~-4!"==".pdf" set "SAIDA=!SAIDA!.pdf"
 
set "LISTA="
set "QTD=0"
for /l %%I in (1,1,!TOTAL_ARQS!) do (
    if "!GRUPO_%%I!"=="!G!" (
        set /a QTD+=1
        set "LISTA=!LISTA! "!FILE_%%I!""
    )
)
 
if !QTD! LSS 2 (
    echo [ERRO] Grupo %G%: informe pelo menos 2 PDFs para juntar.
    exit /b 1
)
 
echo --------------------------------------------------------------
echo Grupo %G%: !QTD! arquivo^(s^) -^> !SAIDA!
 
for %%D in ("!SAIDA!") do set "PASTA_SAIDA=%%~dpD"
if not exist "!PASTA_SAIDA!" mkdir "!PASTA_SAIDA!" >nul 2>&1
 
!gs! -sDEVICE=pdfwrite -dCompatibilityLevel=1.4 -dNOPAUSE -dQUIET -dBATCH -sOutputFile="!SAIDA!" !LISTA!
 
if not exist "!SAIDA!" (
    echo [ERRO] Falha ao gerar: !SAIDA!
    exit /b 1
)
 
for %%F in ("!SAIDA!") do set "TAMANHO=%%~zF"
set /a "TAMANHO_KB=!TAMANHO! / 1024"
echo [OK] !SAIDA!  ^(!TAMANHO_KB! KB^)
exit /b 0
 
