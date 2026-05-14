@echo off
title GaoKao RecSys

echo ============================================
echo   GaoKao RecSys - Starting...
echo ============================================
echo.

cd /d "%~dp0..\RuoYi-Vue-Plus"

echo [Step 1] Kill old processes on port 15432, 6379, 8080...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :15432 ^| findstr LISTENING') do taskkill /f /pid %%a >nul 2>&1
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :6379 ^| findstr LISTENING') do taskkill /f /pid %%a >nul 2>&1
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do taskkill /f /pid %%a >nul 2>&1
echo Done.

echo.
echo [Step 2] Compile backend...
call mvn compile -pl ruoyi-admin -am -Dflatten.skip=true -q
if %errorlevel% neq 0 (
    echo COMPILE FAILED! Check error above.
    pause
    exit /b 1
)

echo.
echo [Step 3] Start backend (embedded PG:15432 + Redis:6379 + App:8080)...
echo Wait 30-60 sec for database init...
echo.
start "GaoKao-Backend" cmd /k "cd /d \"%~dp0..\RuoYi-Vue-Plus\" && mvn spring-boot:run -pl ruoyi-admin -am -Dflatten.skip=true"

echo Backend starting in new window...
echo.
echo ============================================
echo   Backend:  http://localhost:8080
echo   Account:  admin / admin123
echo ============================================
pause
