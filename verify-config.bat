@echo off
REM Patient Service Configuration Verification Script

echo ===============================================
echo Patient Service - Configuration Verification
echo ===============================================
echo.

echo [INFO] Checking configuration files...
echo.

REM Check application.yaml
if exist "src\main\resources\application.yaml" (
    echo [OK] application.yaml exists
    findstr /C:"userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com" src\main\resources\application.yaml >nul
    if errorlevel 1 (
        echo [ERROR] AWS RDS endpoint not found in application.yaml
    ) else (
        echo [OK] AWS RDS endpoint configured correctly
    )

    findstr /C:"kafka-broker.railway.internal" src\main\resources\application.yaml >nul
    if errorlevel 1 (
        echo [ERROR] Railway Kafka endpoint not found
    ) else (
        echo [OK] Railway Kafka endpoint configured correctly
    )
) else (
    echo [ERROR] application.yaml not found
)

echo.

REM Check application-lambda.yml
if exist "src\main\resources\application-lambda.yml" (
    echo [OK] application-lambda.yml exists
    findstr /C:"userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com" src\main\resources\application-lambda.yml >nul
    if errorlevel 1 (
        echo [ERROR] AWS RDS endpoint not found in application-lambda.yml
    ) else (
        echo [OK] Lambda config has AWS RDS endpoint
    )
) else (
    echo [ERROR] application-lambda.yml not found
)

echo.

REM Check SAM template
if exist "template.yaml" (
    echo [OK] template.yaml exists
    findstr /C:"userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com" template.yaml >nul
    if errorlevel 1 (
        echo [ERROR] AWS RDS endpoint not found in template.yaml
    ) else (
        echo [OK] SAM template has correct database URL
    )
) else (
    echo [ERROR] template.yaml not found
)

echo.

REM Check handler class
if exist "src\main\java\com\hcs\patientService\handler\PatientLambdaHandler.java" (
    echo [OK] PatientLambdaHandler.java exists
) else (
    echo [WARNING] PatientLambdaHandler.java not found
)

if exist "src\main\java\com\hcs\patientService\handler\SimpleLambdaHandler.java" (
    echo [OK] SimpleLambdaHandler.java exists (backup handler)
) else (
    echo [WARNING] SimpleLambdaHandler.java not found
)

echo.
echo ===============================================
echo Configuration Summary
echo ===============================================
echo.
echo Database Configuration:
echo   Host: userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com
echo   Port: 3306
echo   Database: hcs_patient_db
echo   Region: eu-north-1 (Stockholm)
echo   Username: root
echo.
echo Kafka Configuration:
echo   Broker: kafka-broker.railway.internal:9092
echo   Consumer Group: notification-service-group
echo.
echo Eureka Configuration:
echo   Server: ec2-13-51-107-50.eu-north-1.compute.amazonaws.com:8761
echo.
echo Service Configuration:
echo   Port: 8083
echo   Name: patientservice
echo.
echo ===============================================
echo Next Steps:
echo ===============================================
echo.
echo 1. Build the project: mvn clean package
echo 2. Test locally: mvn spring-boot:run
echo 3. Build Lambda: build-lambda.bat
echo 4. Deploy to AWS: deploy-lambda.ps1
echo.
echo For detailed instructions, see:
echo   - AWS_CONFIG_UPDATE.md
echo   - AWS_LAMBDA_DEPLOYMENT.md
echo   - LAMBDA_IMPLEMENTATION_SUMMARY.md
echo.
pause

