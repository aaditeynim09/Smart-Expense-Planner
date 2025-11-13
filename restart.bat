@echo off
echo Stopping any running Spring Boot application...
taskkill /F /IM java.exe 2>nul

echo.
echo Starting Smart Expense Backend...
cd /d "%~dp0"
java -jar target\smart-expense-planner-1.0.0.jar

pause
