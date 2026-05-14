@echo off
chcp 65001 >nul
title GaoKao Backend

set SCRIPT_DIR=%~dp0
set BACKEND_DIR=%SCRIPT_DIR%RuoYi-Vue-Plus
set JAVA_HOME=%USERPROFILE%\.jdks\temurin-24
set JAR_FILE=%BACKEND_DIR%\ruoyi-admin\target\ruoyi-admin.jar

echo ============================================
echo   GaoKao Backend Startup (Zero-Install)
echo ============================================

echo.
echo [Check Java]...
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo   [ERROR] Java not found: %JAVA_HOME%
    echo   Please install Java 24 from https://adoptium.net/
    pause
    exit /b 1
)
set PATH=%JAVA_HOME%\bin;%PATH%
echo   Java OK

echo.
echo [1/2] Stopping old backend on ports 8080/15432/6379...
for /f "tokens=5" %%a in ('netstat -ano 2^>nul ^| findstr ":8080" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
)
for /f "tokens=5" %%a in ('netstat -ano 2^>nul ^| findstr ":15432" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
)
for /f "tokens=5" %%a in ('netstat -ano 2^>nul ^| findstr ":6379" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1
)
echo   Ports ready

echo.
echo [2/2] Starting backend (embedded Redis + PostgreSQL)...
cd /d "%SCRIPT_DIR%"
start "GaoKaoBackend" /MIN java -Dfile.encoding=UTF-8 -jar "%JAR_FILE%"
echo   Process launched (first start initializes 28MB database, ~2 min)

echo   Waiting for server (max 120s)...
for /l %%i in (1,1,60) do (
    timeout /t 2 /nobreak >nul
    curl -s -o NUL http://localhost:8080/gaokao/dashboard/statistics 2>nul
    if not errorlevel 1 (
        for /f "tokens=*" %%h in ('curl -s http://localhost:8080/gaokao/dashboard/statistics 2^>nul ^| findstr "200"') do (
            goto success
        )
    )
)

echo.
echo   [WARN] Startup timeout, server may still be initializing
pause
exit /b 0

:success
echo.
echo ============================================
echo   Backend started successfully!
echo   API:  http://localhost:8080
echo   Doc:  http://localhost:8080/swagger-ui.html
echo.
echo   Close this window to keep backend running
echo ============================================
pause
exit /b 0
