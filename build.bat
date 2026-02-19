@echo off
setlocal

rem ===== PATHS =====
set SRC=src
set BIN=bin
set LIB=sqlite-jdbc-3.51.0.0.jar
set DOC=doc

echo.
echo [1/5] Ensuring bin directory exists...
if not exist "%BIN%" mkdir "%BIN%"

echo [2/5] Compiling sources...
dir /b /s "%SRC%\*.java" > sources.tmp
javac -d "%BIN%" -cp ".;%LIB%" @sources.tmp
if errorlevel 1 (
    echo Compilation failed.
    del sources.tmp
    exit /b 1
)
del sources.tmp

echo [3/5] Copying resources...
if exist "%SRC%\resources" (
    xcopy "%SRC%\resources" "%BIN%\resources" /E /I /Y >nul
)

echo [4/5] Generating Javadoc...
javadoc -d "%DOC%" -sourcepath "%SRC%" -subpackages qtouch -classpath ".;%LIB%"
if errorlevel 1 (
    echo Javadoc generation failed.
    exit /b 1
)

echo [5/5] Building JARs...

rem Ensure dist directory exists
if not exist "dist" mkdir "dist"

rem Unified JAR (main: QTOUCHLogin; includes all classes/resources)
set APP_MF=app_manifest.mf
(
echo Main-Class: qtouch.net.QTOUCHLogin
echo Class-Path: ../%LIB%
) > "%APP_MF%"
jar cfm dist\QTouchApp.jar "%APP_MF%" -C "%BIN%" .
del "%APP_MF%"

echo.
echo Build complete. Artifacts:
echo   dist\QTouchApp.jar
echo.
echo To run: java -jar dist\QTouchApp.jar

endlocal
