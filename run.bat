@echo off
echo ========================================
echo Starting Smart Expense Planner Backend
echo ========================================

REM Set Maven path - update this if your Maven is installed elsewhere
set MAVEN_HOME=C:\Users\nimaa\Downloads\apache-maven-3.9.11-bin\apache-maven-3.9.11
set PATH=%MAVEN_HOME%\bin;%PATH%

echo Starting Spring Boot application...
call mvn spring-boot:run

pause
