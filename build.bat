@echo off
echo ========================================
echo Building Smart Expense Planner Backend
echo ========================================

REM Set Maven path - update this if your Maven is installed elsewhere
set MAVEN_HOME=C:\Users\nimaa\Downloads\apache-maven-3.9.11-bin\apache-maven-3.9.11
set PATH=%MAVEN_HOME%\bin;%PATH%

echo Cleaning previous build...
call mvn clean

echo.
echo Compiling project...
call mvn compile

echo.
echo Installing dependencies...
call mvn install -DskipTests

echo.
echo ========================================
echo Build Complete!
echo ========================================
pause
