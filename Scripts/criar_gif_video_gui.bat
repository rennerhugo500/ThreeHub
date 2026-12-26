@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1

set "VIDEO=%~1"
set "SAIDA_PARAM=%~2"
set "INICIO=%~3"
set "DURACAO=%~4"
set "FPS=%~5"
set "LARGURA=%~6"

if "!VIDEO!"=="" (
    echo [ERRO] Nenhum video de entrada informado.
    exit /b 1
)
if not exist "!VIDEO!" (
    echo [ERRO] Arquivo nao encontrado: !VIDEO!
    exit /b 1
)

where ffmpeg >nul 2>nul
if errorlevel 1 (
    echo [ERRO] FFmpeg nao encontrado no PATH.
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

for %%F in ("!VIDEO!") do (
    set "PASTA_VIDEO=%%~dpF"
    set "NOME_VIDEO=%%~nF"
)

if "!SAIDA_PARAM!"=="" (
    set "SAIDA=!PASTA_VIDEO!!NOME_VIDEO!.gif"
) else (
    set "SAIDA=!SAIDA_PARAM!"
)

if "!FPS!"=="" set "FPS=25"
if "!FPS!"=="0" set "FPS="
if "!LARGURA!"=="" set "LARGURA=360"
if "!LARGURA!"=="0" set "LARGURA="

echo Video    : !VIDEO!
echo Saida    : !SAIDA!
if not "!INICIO!"=="" echo Inicio   : !INICIO!
if not "!DURACAO!"=="" echo Duracao  : !DURACAO! segundos
echo FPS      : !FPS!
if not "!LARGURA!"=="" echo Largura  : !LARGURA!px
echo.

set "TEMPDIR=%TEMP%\gif_video_build_%RANDOM%"
mkdir "!TEMPDIR!" >nul 2>&1

set "SSARG="
if not "!INICIO!"=="" set "SSARG=-ss !INICIO!"
set "TARG="
if not "!DURACAO!"=="" set "TARG=-t !DURACAO!"

set "VFARG=fps=!FPS!"
if not "!LARGURA!"=="" set "VFARG=!VFARG!,scale=!LARGURA!:-1:flags=lanczos"

echo Extraindo frames do video, aguarde...
ffmpeg -y !SSARG! -i "!VIDEO!" !TARG! -vf "!VFARG!" "!TEMPDIR!\frame_%%04d.png" -hide_banner -loglevel error

set "CONTADOR=0"
for %%F in ("!TEMPDIR!\frame_*.png") do set /a CONTADOR+=1

if !CONTADOR! EQU 0 (
    echo [ERRO] Nenhum frame foi extraido do video.
    rd /s /q "!TEMPDIR!" >nul 2>&1
    exit /b 1
)

echo Frames extraidos: !CONTADOR!

:: Delay do GIF em centisegundos (1/100s), a partir do FPS informado.
set /a DELAY=100/!FPS!
if !DELAY! LSS 1 set "DELAY=1"

for %%D in ("!SAIDA!") do set "PASTA_SAIDA=%%~dpD"
if not exist "!PASTA_SAIDA!" mkdir "!PASTA_SAIDA!" >nul 2>&1

echo.
echo Montando o GIF final com ImageMagick ^(!MAGICK_CMD!^)...
!MAGICK_CMD! -delay !DELAY! -loop 0 "!TEMPDIR!\frame_*.png" -colors 128 -layers Optimize "!SAIDA!"

set "RESULTADO=0"
if errorlevel 1 (
    echo [ERRO] Falha ao gerar o GIF.
    set "RESULTADO=1"
) else (
    set "NFRAMES="
    for /f %%N in ('ffprobe -v error -count_frames -select_streams v:0 -show_entries stream=nb_read_frames -of default=nokey=1:noprint_wrappers=1 "!SAIDA!" 2^>nul') do set "NFRAMES=%%N"
    if defined NFRAMES echo   Frames no GIF final: !NFRAMES!
    echo [OK] GIF criado em: !SAIDA!

    where gifsicle >nul 2>nul
    if not errorlevel 1 (
        echo Otimizando ainda mais com gifsicle...
        for %%A in ("!SAIDA!") do set "TAM_ANTES=%%~zA"
        gifsicle -b --optimize=3 "!SAIDA!" >nul 2>&1
        for %%A in ("!SAIDA!") do set "TAM_DEPOIS=%%~zA"
        echo   !TAM_ANTES! bytes -^> !TAM_DEPOIS! bytes
    )
)

rd /s /q "!TEMPDIR!" >nul 2>&1
exit /b !RESULTADO!
 
