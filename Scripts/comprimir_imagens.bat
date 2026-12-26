@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul
  
set "PASTA=%~1"
set "QUALIDADE=%~2"
set "PASTA_SAIDA_PARAM=%~3"
 
if "%PASTA%"=="" (
    echo [ERRO] Pasta nao informada.
    exit /b 1
)
 
if not exist "%PASTA%" (
    echo [ERRO] A pasta informada nao existe: %PASTA%
    exit /b 1
)
 
if "%QUALIDADE%"=="" (
    set "QUALIDADE=75"
)
 
set "MOGRIFY_CMD="
where magick >nul 2>nul
if not errorlevel 1 set "MOGRIFY_CMD=magick mogrify"
if not defined MOGRIFY_CMD (
    where mogrify >nul 2>nul
    if not errorlevel 1 set "MOGRIFY_CMD=mogrify"
)
 
if not defined MOGRIFY_CMD (
    echo [ERRO] ImageMagick nao foi encontrado no PATH do sistema.
    exit /b 1
)
 
echo Usando comando: %MOGRIFY_CMD%
echo.
 
if "%PASTA_SAIDA_PARAM%"=="" (
    set "SAIDA=%PASTA%\imagens_comprimidas"
) else (
    set "SAIDA=%PASTA_SAIDA_PARAM%"
    if "!SAIDA:~-1!"=="\" set "SAIDA=!SAIDA:~0,-1!"
)
for %%A in ("%PASTA%") do for %%B in ("%SAIDA%") do if /I "%%~fA"=="%%~fB" (
    echo [ERRO] A pasta de saida nao pode ser a de entrada.
    exit /b 1
)
if not exist "%SAIDA%" mkdir "%SAIDA%"
 
echo Copiando imagens de: "%PASTA%"
echo.
 
set "ENCONTROU=0"
for %%F in ("%PASTA%\*.jpg" "%PASTA%\*.jpeg" "%PASTA%\*.png") do (
    copy /Y "%%F" "%SAIDA%\" >nul
    set "ENCONTROU=1"
    echo   copiado: %%~nxF
)
 
if "%ENCONTROU%"=="0" (
    echo [AVISO] Nenhuma imagem .jpg, .jpeg ou .png encontrada em "%PASTA%".
    exit /b 1
)
 
echo.
echo Comprimindo (qualidade JPG: %QUALIDADE%; PNG usa compressao maxima sem perdas)...
echo.
 
for %%F in ("%SAIDA%\*.jpg" "%SAIDA%\*.jpeg") do (
    for %%A in ("%%F") do set "TAM_ANTES=%%~zA"
    %MOGRIFY_CMD% -quality %QUALIDADE% -strip "%%F"
    for %%A in ("%%F") do echo   %%~nxF : !TAM_ANTES! bytes ANTES  -^>  %%~zA bytes DEPOIS
)
 
for %%F in ("%SAIDA%\*.png") do (
    for %%A in ("%%F") do set "TAM_ANTES=%%~zA"
    %MOGRIFY_CMD% -strip -define png:compression-level=9 "%%F"
    for %%A in ("%%F") do echo   %%~nxF : !TAM_ANTES! bytes ANTES  -^>  %%~zA bytes DEPOIS
)
 
echo.
echo Compressao concluida.
echo Imagens comprimidas salvas em: "%SAIDA%"
exit /b 0
 
