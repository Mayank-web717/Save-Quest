@echo off
cd frontend
echo Starting Savings Tracker Swing Client...
mvn exec:java -Dexec.mainClass="com.gamifiedsavings.swing.SavingsTrackerSwingApp" -Dexec.cleanupDaemonThreads=false
pause