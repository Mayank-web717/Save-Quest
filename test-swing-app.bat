@echo off
echo ========================================
echo   Testing Swing Application Startup
echo ========================================
echo.

echo Checking Java version...
java -version
echo.

echo Checking Maven version...
mvn -version
echo.

echo Compiling the application...
cd backend
mvn clean compile -q
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo.
echo Compilation successful! Starting Swing application...
echo.
echo Note: The application window should open shortly.
echo Close the application window to return to this prompt.
echo.

mvn exec:java -Dexec.mainClass="com.gamifiedsavings.swing.SavingsTrackerApp" -Dexec.cleanupDaemonThreads=false -q

echo.
echo Application closed.
pause