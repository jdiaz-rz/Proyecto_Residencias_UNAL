@echo off
REM ==========================================================
REM  SAPRU - compilar y ejecutar en Windows
REM  Uso:  ejecutar.bat              -> abre la ventana (prototipo)
REM        ejecutar.bat pruebas      -> pruebas funcionales
REM        ejecutar.bat rendimiento  -> analisis de rendimiento (tarda 1-3 min)
REM ==========================================================
cd /d "%~dp0"
chcp 65001 >nul

where javac >nul 2>nul
if errorlevel 1 (
    echo No se encontro "javac". Instale el JDK 17 o superior y vuelva a intentarlo.
    pause
    exit /b 1
)

echo Compilando...
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -sourcepath src src\unal\residencias\*.java src\unal\residencias\estructuras\*.java src\unal\residencias\utils\*.java src\unal\residencias\ui\*.java src\unal\residencias\pruebas\*.java
if errorlevel 1 (
    echo Error al compilar.
    pause
    exit /b 1
)

if /i "%1"=="pruebas" (
    java -Dstdout.encoding=UTF-8 -cp bin unal.residencias.pruebas.PruebasFuncionales
) else if /i "%1"=="rendimiento" (
    java -Xmx3g -Dstdout.encoding=UTF-8 -cp bin unal.residencias.pruebas.MainPruebasRendimiento
) else (
    echo Abriendo la ventana de SAPRU...
    java -Xmx2g -cp bin unal.residencias.Main
)
