@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul 2>&1
 
set "entrada=%~1"
set "opcao=%~2"
set "pasta_saida=%~3"
 
if "!entrada!"=="" (
    echo [ERRO] Nenhum arquivo PDF informado.
    exit /b 1
)
if not exist "!entrada!" (
    echo [ERRO] Arquivo nao encontrado: !entrada!
    exit /b 1
)
 
if "!opcao!"=="" set "opcao=3"
if "!opcao!"=="1" set "qualidade=/prepress"
if "!opcao!"=="2" set "qualidade=/printer"
if "!opcao!"=="3" set "qualidade=/ebook"
if "!opcao!"=="4" set "qualidade=/screen"
if "!opcao!"=="5" set "qualidade=/screen"
if not defined qualidade (
    echo [AVISO] Qualidade invalida, usando Media.
    set "qualidade=/ebook"
)
 
where gswin64c >nul 2>nul
if !errorlevel!==0 (
    set "gs=gswin64c"
) else (
    where gs >nul 2>nul
    if !errorlevel!==0 (
        set "gs=gs"
    ) else (
        echo [ERRO] Ghostscript nao encontrado no PATH.
        exit /b 1
    )
)
 
set "dir=%~dp1"
set "nome=%~n1"
 
if "!pasta_saida!"=="" (
    set "saida=!dir!!nome!_compactado.pdf"
) else (
    if "!pasta_saida:~-1!"=="\" set "pasta_saida=!pasta_saida:~0,-1!"
    if not exist "!pasta_saida!\" (
        echo [AVISO] Pasta de saida nao encontrada. Criando: !pasta_saida!
        mkdir "!pasta_saida!" >nul 2>&1
        if errorlevel 1 (
            echo [ERRO] Nao foi possivel criar a pasta de saida.
            exit /b 1
        )
    )
    set "saida=!pasta_saida!\!nome!_compactado.pdf"
)
 
echo Entrada  : "!entrada!"
echo Saida    : "!saida!"
echo Qualidade: !qualidade!
echo.
 
if "!opcao!"=="5" (
    !gs! -sDEVICE=pdfwrite -dCompatibilityLevel=1.4 ^
    -dReconstructXref=true ^
    -dDownsampleColorImages=true -dColorImageResolution=72 ^
    -dDownsampleGrayImages=true -dGrayImageResolution=72 ^
    -dDownsampleMonoImages=true -dMonoImageResolution=72 ^
    -dNOPAUSE -dQUIET -dBATCH ^
    -sOutputFile="!saida!" "!entrada!"
) else (
    !gs! -sDEVICE=pdfwrite -dCompatibilityLevel=1.4 ^
    -dReconstructXref=true ^
    -dPDFSETTINGS=!qualidade! ^
    -dNOPAUSE -dQUIET -dBATCH ^
    -sOutputFile="!saida!" "!entrada!"
)
 
if errorlevel 1 (
    echo [ERRO] Falha ao comprimir "!entrada!"
    exit /b 1
) else (
    echo [OK] Arquivo gerado: !saida!
    exit /b 0
)
 
