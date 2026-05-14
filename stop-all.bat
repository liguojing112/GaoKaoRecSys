@echo off
title GaoKao - Stop All

echo ============================================
echo   GaoKao - Stop All Services
echo ============================================

echo.
echo Stopping all services...
call :killPort 8080
call :killPort 15432
call :killPort 6379
call :killPort 80
call :killPort 8084

echo.
echo Done
pause
exit /b 0

:killPort
for /f "tokens=5" %%a in ('netstat -ano 2^>nul ^| findstr ":%1" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a >nul 2>&1 && echo   Stopped PID %%a (port %1) && goto :killPortDone
)
echo   Port %1 not running
:killPortDone
exit /b 0
