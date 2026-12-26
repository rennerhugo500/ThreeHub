@echo off
setlocal disabledelayedexpansion
chcp 65001 >nul 2>&1

set "PASTA=%~1"
set "LARGURA=%~2"
set "OPC_FILTRO=%~3"
set "OPC_QUAL=%~4"
set "SAIDA=%~5"

if not defined PASTA (
    echo [ERRO] Pasta nao informada.
    exit /b 1
)
if "%PASTA:~-1%"=="\" set "PASTA=%PASTA:~0,-1%"
if not exist "%PASTA%\" (
    echo [ERRO] Pasta nao encontrada: "%PASTA%"
    exit /b 1
)

if not defined LARGURA goto largura_invalida
for /f "delims=0123456789" %%X in ("%LARGURA%") do goto largura_invalida
if "%LARGURA:~0,1%"=="0" goto largura_invalida

set "FILTRO=Lanczos"
if "%OPC_FILTRO%"=="2" set "FILTRO=Catrom"
if "%OPC_FILTRO%"=="3" set "FILTRO=Box"
if "%OPC_FILTRO%"=="4" set "FILTRO=Point"

set "QUALIDADE=90"
if "%OPC_QUAL%"=="1" set "QUALIDADE=95"
if "%OPC_QUAL%"=="3" set "QUALIDADE=75"
if "%OPC_QUAL%"=="4" set "QUALIDADE=60"

set "MOGRIFY="
where magick >nul 2>nul
if not errorlevel 1 set "MOGRIFY=magick mogrify"
if defined MOGRIFY goto tem_magick
where mogrify >nul 2>nul
if not errorlevel 1 set "MOGRIFY=mogrify"
if defined MOGRIFY goto tem_magick
echo [ERRO] ImageMagick nao encontrado no PATH.
exit /b 1

:tem_magick
if not defined SAIDA set "SAIDA=%PASTA%\imagens_redimensionadas"
if "%SAIDA:~-1%"=="\" set "SAIDA=%SAIDA:~0,-1%"
for %%A in ("%PASTA%") do for %%B in ("%SAIDA%") do if /I "%%~fA"=="%%~fB" goto mesma_pasta
if not exist "%SAIDA%\" mkdir "%SAIDA%" >nul 2>&1
if not exist "%SAIDA%\" (
    echo [ERRO] Nao foi possivel criar a pasta de saida.
    exit /b 1
)

echo Largura: %LARGURA%px ^| Filtro: %FILTRO% ^| Qualidade: %QUALIDADE%
echo Saida  : "%SAIDA%"
echo.

set /a OK=0
set /a FALHA=0
for /f "eol=| delims=" %%F in ('dir /b /a-d "%PASTA%\*.jpg" "%PASTA%\*.jpeg" "%PASTA%\*.png" "%PASTA%\*.webp" 2^>nul') do call :processar "%%F"

echo.
echo Concluido: %OK% OK ^| %FALHA% com falha
if %OK%==0 exit /b 1
if %FALHA% GTR 0 exit /b 1
exit /b 0

:largura_invalida
echo [ERRO] Largura invalida. Informe um numero inteiro, ex: 1280
exit /b 1

:mesma_pasta
echo [ERRO] A pasta de saida nao pode ser a propria pasta de entrada.
exit /b 1

:processar
copy /y "%PASTA%\%~1" "%SAIDA%\" >nul 2>&1
if errorlevel 1 goto falhou
%MOGRIFY% -auto-orient -filter %FILTRO% -resize %LARGURA%x -quality %QUALIDADE% "%SAIDA%\%~1"
if errorlevel 1 goto falhou
echo   [OK] %~1
set /a OK+=1
exit /b 0

:falhou
echo   [ERRO] %~1
del "%SAIDA%\%~1" >nul 2>&1
set /a FALHA+=1
exit /b 0
