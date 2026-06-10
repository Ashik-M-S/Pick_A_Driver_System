@echo off
title Pick A Driver - Build and Run
color 0A

SET JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.3.9-hotspot
SET PATH=%JAVA_HOME%\bin;%PATH%
SET PROJECT_DIR=%~dp0
SET SRC=%PROJECT_DIR%src
SET LIB=%PROJECT_DIR%lib\mysql-connector-j-9.4.0.jar
SET OUT=%PROJECT_DIR%out

echo ================================================
echo   Pick A Driver System - Starting...
echo ================================================
echo.

:: Create output directory
if not exist "%OUT%" mkdir "%OUT%"

:: Compile
echo [1/2] Compiling Java source files...
javac -cp "%LIB%" -d "%OUT%" "%SRC%\*.java"
IF %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Compilation failed. Check the error messages above.
    pause
    exit /b 1
)
echo [OK] Compilation successful!
echo.

:: Run
echo [2/2] Launching application...
java -cp "%OUT%;%LIB%" MainLogin
IF %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Application crashed. Check the error above.
    pause
)
