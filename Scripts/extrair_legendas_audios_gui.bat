@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1
 
set "VIDEO=%~1"
set "PASTA_SAIDA_PARAM=%~2"
if "%VIDEO%"=="" (
    echo Uso: extrair_legendas_audios_gui.bat "video.mkv"
    exit /b 1
)
 
for %%F in ("%VIDEO%") do (
    set "VIDEO_COMPLETO=%%~fF"
    set "NOME=%%~nF"
    set "PASTA_VIDEO=%%~dpF"
)
 
if "!PASTA_SAIDA_PARAM!"=="" (
    set "SAIDA=!PASTA_VIDEO!!NOME!_legendas_audios"
) else (
    if "!PASTA_SAIDA_PARAM:~-1!"=="\" set "PASTA_SAIDA_PARAM=!PASTA_SAIDA_PARAM:~0,-1!"
    set "SAIDA=!PASTA_SAIDA_PARAM!\!NOME!_legendas_audios"
)
mkdir "!SAIDA!" 2>nul
 
pushd "!SAIDA!"
 
echo ================================
echo  Extraindo LEGENDAS de:
echo  !VIDEO_COMPLETO!
echo ================================
 
set "ACHOU_LEGENDA=0"
set "FALHOU=0"

for /f "tokens=1,2 delims=," %%a in ('ffprobe -v error -select_streams s -show_entries "stream=index,codec_name" -of "csv=p=0" "!VIDEO_COMPLETO!"') do (
    set "IDX=%%a"
    set "CODEC=%%b"
    set "ACHOU_LEGENDA=1"
    set "EXT="
    if /I "!CODEC!"=="subrip" set "EXT=srt"
    if /I "!CODEC!"=="mov_text" set "EXT=srt"
    if /I "!CODEC!"=="text" set "EXT=srt"
    if /I "!CODEC!"=="ass" set "EXT=ass"
    if /I "!CODEC!"=="ssa" set "EXT=ass"
    if /I "!CODEC!"=="webvtt" set "EXT=vtt"

    if defined EXT (
        echo Faixa !IDX! ^(!CODEC!^) -^> !NOME!_legenda_!IDX!.!EXT!
        ffmpeg -y -v error -i "!VIDEO_COMPLETO!" -map 0:!IDX! "!NOME!_legenda_!IDX!.!EXT!"
        if errorlevel 1 set "FALHOU=1"
    ) else (
        echo Faixa !IDX! ^(!CODEC!^) nao suportada ^(provavelmente legenda em imagem^) - pulando
    )
)

if "!ACHOU_LEGENDA!"=="0" echo Nenhuma faixa de legenda encontrada.
 
echo.
echo ================================
echo  Extraindo AUDIOS de:
echo  !VIDEO_COMPLETO!
echo ================================
 
set "ACHOU_AUDIO=0"
 
for /f "tokens=1,2 delims=," %%a in ('ffprobe -v error -select_streams a -show_entries "stream=index,codec_name" -of "csv=p=0" "!VIDEO_COMPLETO!"') do (
    set "IDX=%%a"
    set "CODEC=%%b"
    set "ACHOU_AUDIO=1"
    echo Faixa !IDX! ^(!CODEC!^) -^> !NOME!_audio_!IDX!_!CODEC!.mka
    ffmpeg -y -v error -i "!VIDEO_COMPLETO!" -map 0:!IDX! -c copy "!NOME!_audio_!IDX!_!CODEC!.mka"
    if errorlevel 1 set "FALHOU=1"
)
 
if "!ACHOU_AUDIO!"=="0" echo Nenhuma faixa de audio encontrada.
 
popd
 
echo.
echo Concluido. Arquivos salvos em:
echo !SAIDA!
if "!FALHOU!"=="1" echo [ERRO] Uma ou mais faixas falharam.
exit /b !FALHOU!
 
