@echo off
title GaoKao - Start All

set SCRIPT_DIR=%~dp0

echo ============================================
echo   GaoKao - Start All
echo ============================================
echo.

echo === Step 1: Starting Backend ===
call "%SCRIPT_DIR%start-backend.bat"
if errorlevel 1 (
    echo [ERROR] Backend failed to start
    pause
    exit /b 1
)

echo.
echo === Step 2: Starting Frontend ===
call "%SCRIPT_DIR%start-frontend.bat"

pause
