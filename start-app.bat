@echo off
echo Starting Gamified Savings Application...

REM Start backend server in a new window
start cmd /k "cd backend && mvn spring-boot:run"

REM Wait a few seconds for backend to initialize
timeout /t 5

REM Start frontend server in a new window
start cmd /k "cd frontend && npm start"

echo Services started:
echo Backend API: http://localhost:8080/api
echo Frontend Web: http://localhost:3000
echo.
echo Press any key to stop all services...
pause

REM Kill all related processes
taskkill /F /IM java.exe
taskkill /F /FI "WINDOWTITLE eq npm"