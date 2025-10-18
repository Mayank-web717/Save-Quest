@echo off
echo ========================================
echo   Gamified Savings Tracker
echo ========================================
echo.

echo Starting the backend server...
echo.

cd backend
start "Savings Tracker Backend" cmd /k "mvn spring-boot:run"
cd ..

echo Backend is starting up...
echo.
echo Once the backend is running:
echo 1. Press Alt+L O to open Live Preview
echo 2. Choose frontend/index.html
echo.
echo API will be available at: http://localhost:8080/api
echo.
echo Press any key to exit...
pause > nul
