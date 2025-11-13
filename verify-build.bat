@echo off
echo ========================================
echo Verifying Build Environment
echo ========================================

REM Set Maven path
set MAVEN_HOME=C:\Users\nimaa\Downloads\apache-maven-3.9.11-bin\apache-maven-3.9.11
set PATH=%MAVEN_HOME%\bin;%PATH%

echo.
echo 1. Checking Java Version...
java -version
echo.

echo 2. Checking Maven Version...
call mvn -version
echo.

echo 3. Checking JAVA_HOME...
echo JAVA_HOME=%JAVA_HOME%
echo.

echo 4. Cleaning previous build...
call mvn clean
echo.

echo 5. Compiling with verbose output...
call mvn compile -X > compile-log.txt 2>&1
echo Compilation log saved to compile-log.txt
echo.

echo 6. Installing project...
call mvn install -DskipTests
echo.

echo ========================================
echo Verification Complete!
echo ========================================
echo.
echo If build succeeded, you should see:
echo [INFO] BUILD SUCCESS
echo.
pause
