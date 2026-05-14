@echo off
title Stop Services

echo Stopping GaoKao RecSys...

for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    taskkill /f /pid %%a >nul 2>&1
    echo Backend stopped (PID: %%a)
)

for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8084 ^| findstr LISTENING') do (
    taskkill /f /pid %%a >nul 2>&1
    echo Frontend stopped (PID: %%a)
)

echo Done.
pause
