@echo off
setlocal

rem ============================================
rem Simple runner: build then launch unified jar
rem ============================================

echo Building application...
call "%~dp0build.bat"
if errorlevel 1 (
    echo Build failed; exiting.
    exit /b 1
)

echo Launching QTouch (login)...
java -jar "%~dp0dist\QTouchApp.jar"

endlocal
