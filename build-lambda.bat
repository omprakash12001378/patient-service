@echo off
REM Patient Service AWS Lambda Build Script (Windows)
REM This script builds the Lambda-ready JAR package

echo ===============================================
echo Patient Service - AWS Lambda Build
echo ===============================================
echo.

cd /d "%~dp0"

echo Step 1: Cleaning previous builds...
call mvn clean
if errorlevel 1 (
    echo Build clean failed!
    exit /b 1
)

echo.
echo Step 2: Building Lambda package...
call mvn package -DskipTests
if errorlevel 1 (
    echo Build failed!
    exit /b 1
)

echo.
echo Step 3: Verifying build artifacts...
if exist "target\patientService-0.0.1-SNAPSHOT-aws.jar" (
    echo [SUCCESS] AWS Lambda JAR created successfully
    dir target\patientService-0.0.1-SNAPSHOT-aws.jar
) else (
    echo [ERROR] AWS Lambda JAR not found!
    exit /b 1
)

echo.
echo ===============================================
echo Build completed successfully!
echo ===============================================
echo.
echo Lambda JAR location: target\patientService-0.0.1-SNAPSHOT-aws.jar
echo.
echo Next steps:
echo   1. Deploy with SAM: sam deploy --guided
echo   2. Or upload JAR to AWS Lambda Console
echo   3. Set handler: com.hcs.patientService.handler.PatientLambdaHandler::handleRequest
echo.
pause

