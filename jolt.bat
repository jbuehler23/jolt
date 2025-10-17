@echo off
REM Jolt launcher script for Windows

set SCRIPT_DIR=%~dp0
set JAR_FILE=%SCRIPT_DIR%target\jolt-0.1.0-jar-with-dependencies.jar

if not exist "%JAR_FILE%" (
    echo Error: Jolt JAR not found. Please build with: mvn clean package
    exit /b 1
)

java -jar "%JAR_FILE%" %*
