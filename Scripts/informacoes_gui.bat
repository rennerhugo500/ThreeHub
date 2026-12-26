@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1
 
if "%~1"=="" (
    echo Uso: informacoes_gui.bat "video.mp4" opcao
    echo   opcao: 1 = mostrar na tela / 2 = gerar JSON
    exit /b 1
)
 
set "video=%~1"
set "opcao=%~2"
set "output=%~dpn1_info.json"
 
if "%opcao%"=="" set "opcao=1"
 
if "%opcao%"=="2" goto gerar_json
goto mostrar_tela
 
:mostrar_tela
echo === VIDEO / FORMATO ===
ffprobe -v error -select_streams v:0 -show_entries format=duration,size,format_name:stream=codec_name,width,height,pix_fmt,avg_frame_rate,bit_rate -of default "%video%"
echo.
echo === AUDIO ===
ffprobe -v error -select_streams a:0 -show_entries stream=codec_name,sample_rate,bit_rate,channels -of default "%video%"
echo.
set "QTD_AUDIOS=0"
for /f "tokens=1,2 delims=," %%a in ('ffprobe -v error -select_streams a -show_entries "stream=index:stream_tags=language" -of "csv=p=0" "%video%" 2^>nul') do (
    set /a QTD_AUDIOS+=1
    set "IDIOMA=%%b"
    if "!IDIOMA!"=="" set "IDIOMA=desconhecido"
    echo   Faixa %%a - idioma: !IDIOMA!
)
echo Total de faixas de audio: %QTD_AUDIOS%
echo.
echo === LEGENDAS ===
set "QTD_LEGENDAS=0"
for /f "tokens=1,2 delims=," %%a in ('ffprobe -v error -select_streams s -show_entries "stream=index:stream_tags=language" -of "csv=p=0" "%video%" 2^>nul') do (
    set /a QTD_LEGENDAS+=1
    set "IDIOMA=%%b"
    if "!IDIOMA!"=="" set "IDIOMA=desconhecido"
    echo   Faixa %%a - idioma: !IDIOMA!
)
echo Total de legendas: %QTD_LEGENDAS%
exit /b 0
 
:gerar_json
echo { > "%output%"
echo "video": >> "%output%"
ffprobe -v error -select_streams v:0 -show_entries format=duration,size,format_name:stream=codec_name,width,height,pix_fmt,avg_frame_rate,bit_rate -of json "%video%" >> "%output%"
echo , >> "%output%"
echo "audio": >> "%output%"
ffprobe -v error -select_streams a:0 -show_entries stream=codec_name,sample_rate,bit_rate,channels -of json "%video%" >> "%output%"
echo , >> "%output%"
 
set "QTD_AUDIOS=0"
set "PRIMEIRO_A=1"
echo "audio_idiomas": [ >> "%output%"
for /f "tokens=1,2 delims=," %%a in ('ffprobe -v error -select_streams a -show_entries "stream=index:stream_tags=language" -of "csv=p=0" "%video%" 2^>nul') do (
    set /a QTD_AUDIOS+=1
    set "IDIOMA=%%b"
    if "!IDIOMA!"=="" set "IDIOMA=desconhecido"
    if "!PRIMEIRO_A!"=="1" (
        echo   {"faixa": %%a, "idioma": "!IDIOMA!"} >> "%output%"
        set "PRIMEIRO_A=0"
    ) else (
        echo   ,{"faixa": %%a, "idioma": "!IDIOMA!"} >> "%output%"
    )
)
echo ], >> "%output%"
echo "audio_count": %QTD_AUDIOS%, >> "%output%"
 
set "QTD_LEGENDAS=0"
set "PRIMEIRO_L=1"
echo "legendas_idiomas": [ >> "%output%"
for /f "tokens=1,2 delims=," %%a in ('ffprobe -v error -select_streams s -show_entries "stream=index:stream_tags=language" -of "csv=p=0" "%video%" 2^>nul') do (
    set /a QTD_LEGENDAS+=1
    set "IDIOMA=%%b"
    if "!IDIOMA!"=="" set "IDIOMA=desconhecido"
    if "!PRIMEIRO_L!"=="1" (
        echo   {"faixa": %%a, "idioma": "!IDIOMA!"} >> "%output%"
        set "PRIMEIRO_L=0"
    ) else (
        echo   ,{"faixa": %%a, "idioma": "!IDIOMA!"} >> "%output%"
    )
)
echo ], >> "%output%"
echo "legendas_count": %QTD_LEGENDAS% >> "%output%"
echo } >> "%output%"
echo Arquivo JSON gerado em: %output%
exit /b 0
 
