@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1
 
set "ARQUIVO=%~1"
set "PASTA_SAIDA=%~2"
set "OPCAO=%~3"
set "FPSVAL=%~4"
 
if "!ARQUIVO!"=="" (
    echo [ERRO] Nenhum arquivo de video/gif informado.
    exit /b 1
)
if not exist "!ARQUIVO!" (
    echo [ERRO] Arquivo nao encontrado: !ARQUIVO!
    exit /b 1
)
 
where ffmpeg >nul 2>nul
if errorlevel 1 (
    echo [ERRO] FFmpeg nao encontrado no PATH.
    exit /b 1
)
 
if "!OPCAO!"=="" set "OPCAO=1"
 
if "!OPCAO!"=="1" (
    set "FILTRO="
) else if "!OPCAO!"=="2" (
    set "FILTRO=-vf fps=1"
) else if "!OPCAO!"=="3" (
    if "!FPSVAL!"=="" (
        echo [ERRO] Opcao 3 requer o valor de fps como 4o argumento.
        exit /b 1
    )
    set "FILTRO=-vf fps=!FPSVAL!"
) else (
    echo [AVISO] Opcao invalida, usando todos os frames.
    set "FILTRO="
)
 
for %%N in ("!ARQUIVO!") do set "NOME=%%~nN"
for %%P in ("!ARQUIVO!") do set "PASTA_ORIGEM=%%~dpP"
 
if "!PASTA_SAIDA!"=="" (
    set "PASTA_SAIDA=!PASTA_ORIGEM!!NOME!_frames"
) else (
    if "!PASTA_SAIDA:~-1!"=="\" set "PASTA_SAIDA=!PASTA_SAIDA:~0,-1!"
    set "PASTA_SAIDA=!PASTA_SAIDA!\!NOME!_frames"
)
 
if not exist "!PASTA_SAIDA!\" (
    mkdir "!PASTA_SAIDA!" >nul 2>&1
    if errorlevel 1 (
        echo [ERRO] Nao foi possivel criar a pasta de saida: !PASTA_SAIDA!
        exit /b 1
    )
)
 
echo Arquivo    : !ARQUIVO!
echo Pasta saida: !PASTA_SAIDA!
echo Opcao      : !OPCAO!
echo.
echo Extraindo frames, aguarde...
 
ffmpeg -y -i "!ARQUIVO!" !FILTRO! "!PASTA_SAIDA!\frame_%%04d.png" -hide_banner -loglevel error
 
if errorlevel 1 (
    echo [ERRO] Falha ao processar o arquivo.
    exit /b 1
) else (
    echo [OK] Frames extraidos com sucesso em: !PASTA_SAIDA!
    exit /b 0
)
 
