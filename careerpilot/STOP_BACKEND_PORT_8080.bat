@echo off
setlocal

echo Checking port 8080...
for /f "tokens=5" %%p in ('netstat -ano ^| findstr /r /c:":8080 .*LISTENING"') do (
    echo Stopping process %%p on port 8080...
    taskkill /PID %%p /F
    if errorlevel 1 (
        echo Could not stop process %%p. Close it manually or run this file as Administrator.
        exit /b 1
    )
    echo Port 8080 is now free.
    exit /b 0
)

echo No process is listening on port 8080.
