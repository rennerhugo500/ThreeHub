@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul
 
if "%~1"=="" (
    echo [ERRO] Nenhuma pasta de imagens foi informada.
    echo Uso: criar_gif_gui.bat "pasta_imagens" "saida.gif" fps largura
    exit /b 1
)
 
where ffmpeg >nul 2>nul
if errorlevel 1 (
    echo [ERRO] FFmpeg nao encontrado no PATH.
    echo Instale com: winget install ffmpeg
    exit /b 1
)
 
set "MAGICK_CMD="
where magick >nul 2>nul
if not errorlevel 1 set "MAGICK_CMD=magick"
if not defined MAGICK_CMD (
    where convert >nul 2>nul
    if not errorlevel 1 set "MAGICK_CMD=convert"
)
if not defined MAGICK_CMD (
    echo [ERRO] ImageMagick nao encontrado no PATH ^(necessario para montar o GIF final^).
    exit /b 1
)
 
set "PASTAORIGEM=%~1"
if "!PASTAORIGEM:~-1!"=="\" set "PASTAORIGEM=!PASTAORIGEM:~0,-1!"
 
if not exist "!PASTAORIGEM!\" (
    echo [ERRO] Pasta nao encontrada: !PASTAORIGEM!
    exit /b 1
)
 
set "SAIDA_PARAM=%~2"
set "FPS=%~3"
set "LARGURA=%~4"
 
if "!FPS!"=="" set "FPS=10"
 
if "!SAIDA_PARAM!"=="" (
    for %%P in ("!PASTAORIGEM!") do set "SAIDA=%%~dpP%%~nxP.gif"
) else (
    set "SAIDA=!SAIDA_PARAM!"
)
 
set "TEMPDIR=%TEMP%\gif_build_%RANDOM%"
mkdir "%TEMPDIR%"
set /a COUNT=0
 
echo.
echo   Pasta:    !PASTAORIGEM!
echo   Saida:    !SAIDA!
echo   FPS:      !FPS!
echo   Largura:  !LARGURA!
echo   Procurando imagens (.png/.jpg/.jpeg)...
 
set "CONVERTIDAS=0"
 
for /f "delims=" %%F in ('dir /b /a-d "!PASTAORIGEM!\*.png" "!PASTAORIGEM!\*.jpg" "!PASTAORIGEM!\*.jpeg" 2^>nul') do (
    set /a COUNT+=1
    set "EXT2=%%~xF"
    set "ORIG=!TEMPDIR!\orig_tmp!EXT2!"
    del "!ORIG!" >nul 2>&1
    copy "!PASTAORIGEM!\%%F" "!ORIG!" >nul 2>&1
    if exist "!ORIG!" (
        set /a CONVERTIDAS+=1
        set "NUM=000!CONVERTIDAS!"
        set "NUM=!NUM:~-4!"
        ffmpeg -y -i "!ORIG!" "!TEMPDIR!\frame_!NUM!.png" -hide_banner -loglevel error
        del "!ORIG!" >nul 2>&1
    ) else (
        echo [AVISO] Nao foi possivel ler "%%F" ^(se for do OneDrive, pode ser um arquivo ainda nao baixado - verifique o icone de sincronizacao^). Pulando este frame.
    )
)
 
echo   Imagens encontradas: !COUNT!  ^| Convertidas com sucesso: !CONVERTIDAS!
 
if !CONVERTIDAS! equ 0 (
    echo [ERRO] Nenhuma imagem foi convertida com sucesso.
    rmdir /s /q "%TEMPDIR%" >nul 2>nul
    exit /b 1
)
 
set /a DELAY=100/!FPS!
if !DELAY! LSS 1 set "DELAY=1"
 
if "!LARGURA!"=="" (
    set "RESIZEARG="
) else (
    set "RESIZEARG=-resize !LARGURA!x"
)
 
echo.
echo   Montando o GIF final com ImageMagick ^(!MAGICK_CMD!^)...
!MAGICK_CMD! -delay !DELAY! -loop 0 !RESIZEARG! "!TEMPDIR!\frame_*.png" -layers Optimize "!SAIDA!"
 
set "RESULTADO=0"
if errorlevel 1 (
    echo.
    echo [ERRO] Falha ao gerar o GIF.
    set "RESULTADO=1"
) else (
    echo.
    set "NFRAMES="
    for /f %%N in ('ffprobe -v error -count_frames -select_streams v:0 -show_entries stream=nb_read_frames -of default=nokey=1:noprint_wrappers=1 "!SAIDA!" 2^>nul') do set "NFRAMES=%%N"
    if defined NFRAMES (
        echo   Frames no GIF final: !NFRAMES!
    )
    echo [OK] GIF criado em: !SAIDA!
)
 
rmdir /s /q "%TEMPDIR%" >nul 2>nul
exit /b !RESULTADO!
 
