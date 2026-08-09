@echo off
setlocal

title CareerPilot AI Launcher

set "ROOT=%~dp0"

echo ==========================================
echo        CareerPilot AI
echo ==========================================
echo.

echo [1/3] Starting MySQL...
cd /d "%ROOT%"
docker compose up -d

if errorlevel 1 (
    echo.
    echo ERROR: Docker/MySQL could not be started.
    pause
    exit /b 1
)

echo MySQL started.
echo.

echo [2/3] Starting Spring Boot backend...
netstat -ano | findstr /r /c:":8080 .*LISTENING" >nul
if not errorlevel 1 (
    echo Backend port 8080 is already in use.
    echo If CareerPilot is already running, keep using it.
    echo To restart it, close the backend terminal or run STOP_BACKEND_PORT_8080.bat first.
) else (
    start "CareerPilot Backend" cmd /k "cd /d ""%ROOT%backend"" && .\mvnw.cmd spring-boot:run"
)

echo Backend starting...
echo.

echo [3/3] Starting React frontend...
start "CareerPilot Frontend" cmd /k "cd /d ""%ROOT%frontend"" && npm run dev"

echo Frontend starting...
echo.

echo Waiting for services...
timeout /t 10 /nobreak >nul

echo Opening CareerPilot AI...
start "" "http://localhost:5173/login"

echo.
echo ==========================================
echo CareerPilot AI is starting!
echo.
echo Frontend: http://localhost:5173
echo Backend:  http://localhost:8080
echo Swagger:  http://localhost:8080/swagger-ui.html
echo ==========================================
echo.

pause
