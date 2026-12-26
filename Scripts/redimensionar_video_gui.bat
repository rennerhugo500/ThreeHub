@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
 
if "%~1"=="" (
    echo [ERRO] Nenhum video de entrada foi informado.
    exit /b 1
)
 
set "ARQUIVO=%~1"
set "SAIDA_PARAM=%~2"
set "OPCAO=%~3"
set "THREADS=%~4"
if "%THREADS%"=="" set "THREADS=4"
 
set "PASTA=%~dp1"
set "NOME=%~n1"
set "EXT=%~x1"
 
if "%OPCAO%"=="" (
    echo [ERRO] Opcao de resolucao nao informada.
    echo Opcoes validas: 1=1080p 2=720p 3=480p 4=360p 5=240p 6=144p 7=2160p
    exit /b 1
)
 
set "ALTURA="
set "SUFIXO="
 
if %OPCAO%==1 (
    set ALTURA=1080
    set SUFIXO=1080p
)
if %OPCAO%==2 (
    set ALTURA=720
    set SUFIXO=720p
)
if %OPCAO%==3 (
    set ALTURA=480
    set SUFIXO=480p
)
if %OPCAO%==4 (
    set ALTURA=360
    set SUFIXO=360p
)
if %OPCAO%==5 (
    set ALTURA=240
    set SUFIXO=240p
)
if %OPCAO%==6 (
    set ALTURA=144
    set SUFIXO=144p
)
if %OPCAO%==7 (
    set ALTURA=2160
    set SUFIXO=2160p_upscale
)
 
if "%ALTURA%"=="" (
    echo [ERRO] Opcao de resolucao invalida: %OPCAO%
    exit /b 1
)
 
if "%SAIDA_PARAM%"=="" (
    set "SAIDA=%PASTA%%NOME%_%SUFIXO%%EXT%"
) else (
    set "SAIDA=%SAIDA_PARAM%"
)
 
echo ============================================
echo   REDIMENSIONAR VIDEO
echo ============================================
echo   Arquivo:   %~nx1
echo   Resolucao: %SUFIXO%
echo   Saida:     %SAIDA%
echo   Threads:   %THREADS% (0 = automatico/todos os nucleos)
echo ============================================
echo.
echo Processando... aguarde.
echo.
 
if %OPCAO%==7 (
    ffmpeg -y -i "%ARQUIVO%" -vf "scale=-2:2160:flags=lanczos" -c:v libx264 -crf 18 -preset slow -threads %THREADS% -c:a copy "%SAIDA%"
) else (
    ffmpeg -y -i "%ARQUIVO%" -vf "scale=-2:%ALTURA%" -c:v libx264 -crf 20 -preset medium -threads %THREADS% -c:a copy "%SAIDA%"
)
 
if errorlevel 1 goto falhou
echo.
echo [OK] Arquivo gerado: "%SAIDA%"
exit /b 0

:falhou
echo.
echo [ERRO] O ffmpeg falhou.
exit /b 1
