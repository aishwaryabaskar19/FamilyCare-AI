@echo off
echo Starting FamilyCare AI Backend...
start "FamilyCare AI Backend" cmd /k "cd family-ai-backend && mvn spring-boot:run"

echo Waiting for backend to initialize...
timeout /t 10

echo Opening Frontend...
start family-ai-frontend/index.html

echo.
echo Project is running!
echo Backend: http://localhost:8080
echo Frontend: opened in default browser
echo.
pause
