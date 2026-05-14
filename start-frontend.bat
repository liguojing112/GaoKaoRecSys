@echo off
title GaoKao Frontend

set SCRIPT_DIR=%~dp0
set FRONTEND_DIR=%SCRIPT_DIR%plus-ui

echo ============================================
echo   GaoKao Frontend Startup
echo ============================================

echo.
echo [1/3] Stopping old frontend on port 8084...
for /f "tokens=5" %%a in ('netstat -ano 2^>nul ^| findstr ":8084" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1 && echo   Stopped PID %%a
)

echo.
echo [2/3] Checking environment...
where node >nul 2>&1 || (
    echo   [ERROR] Node.js not found
    pause
    exit /b 1
)
for /f "tokens=*" %%i in ('node -v') do echo   Node: %%i

where pnpm >nul 2>&1 || (
    echo   [ERROR] pnpm not found
    pause
    exit /b 1
)
for /f "tokens=*" %%i in ('pnpm -v') do echo   pnpm: %%i

if not exist "%FRONTEND_DIR%\package.json" (
    echo   [ERROR] Frontend project not found: %FRONTEND_DIR%
    pause
    exit /b 1
)

echo.
echo [3/3] Starting frontend dev server...
cd /d "%FRONTEND_DIR%"

echo.
echo ============================================
echo   URL:  http://localhost:8084
echo   API:  /dev-api -^> http://localhost:8080
echo   Press Ctrl+C to stop
echo ============================================
echo.

pnpm dev

echo.
echo Frontend stopped
pause
