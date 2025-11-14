# Patient Service AWS Lambda Deployment Script
# This script deploys the Patient Service to AWS Lambda

param(
    [Parameter(Mandatory=$false)]
    [string]$FunctionName = "patient-service",

    [Parameter(Mandatory=$false)]
    [string]$Region = "us-east-1",

    [Parameter(Mandatory=$false)]
    [string]$DbUrl = "",

    [Parameter(Mandatory=$false)]
    [string]$DbUsername = "",

    [Parameter(Mandatory=$false)]
    [string]$DbPassword = ""
)

Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "Patient Service - AWS Lambda Deployment" -ForegroundColor Cyan
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host ""

# Check if AWS CLI is installed
$awsCli = Get-Command aws -ErrorAction SilentlyContinue
if (-not $awsCli) {
    Write-Host "[ERROR] AWS CLI is not installed or not in PATH" -ForegroundColor Red
    Write-Host "Please install AWS CLI: https://aws.amazon.com/cli/" -ForegroundColor Yellow
    exit 1
}

# Check if JAR file exists
$jarFile = "target\patientService-0.0.1-SNAPSHOT-aws.jar"
if (-not (Test-Path $jarFile)) {
    Write-Host "[ERROR] Lambda JAR not found: $jarFile" -ForegroundColor Red
    Write-Host "Please run build-lambda.bat first" -ForegroundColor Yellow
    exit 1
}

Write-Host "[INFO] Found Lambda JAR: $jarFile" -ForegroundColor Green
$jarSize = (Get-Item $jarFile).Length / 1MB
Write-Host "[INFO] JAR size: $([math]::Round($jarSize, 2)) MB" -ForegroundColor Green
Write-Host ""

# Collect database credentials if not provided
if ([string]::IsNullOrEmpty($DbUrl)) {
    $DbUrl = Read-Host "Enter Database URL (e.g., jdbc:mysql://rds.region.amazonaws.com:3306/patientdb)"
}

if ([string]::IsNullOrEmpty($DbUsername)) {
    $DbUsername = Read-Host "Enter Database Username"
}

if ([string]::IsNullOrEmpty($DbPassword)) {
    $securePassword = Read-Host "Enter Database Password" -AsSecureString
    $BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    $DbPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)
}

Write-Host ""
Write-Host "[INFO] Checking if Lambda function exists..." -ForegroundColor Yellow

# Check if function exists
$functionExists = $false
try {
    aws lambda get-function --function-name $FunctionName --region $Region 2>$null
    if ($LASTEXITCODE -eq 0) {
        $functionExists = $true
        Write-Host "[INFO] Function exists, will update" -ForegroundColor Yellow
    }
} catch {
    Write-Host "[INFO] Function does not exist, will create" -ForegroundColor Yellow
}

if ($functionExists) {
    # Update existing function
    Write-Host ""
    Write-Host "[INFO] Updating Lambda function code..." -ForegroundColor Yellow

    aws lambda update-function-code `
        --function-name $FunctionName `
        --zip-file "fileb://$jarFile" `
        --region $Region

    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Failed to update function code" -ForegroundColor Red
        exit 1
    }

    Write-Host "[SUCCESS] Function code updated" -ForegroundColor Green

    # Update environment variables
    Write-Host "[INFO] Updating environment variables..." -ForegroundColor Yellow

    $envVars = @{
        SPRING_PROFILES_ACTIVE = "lambda"
        DB_URL = $DbUrl
        DB_USERNAME = $DbUsername
        DB_PASSWORD = $DbPassword
    }

    $envJson = $envVars | ConvertTo-Json -Compress

    aws lambda update-function-configuration `
        --function-name $FunctionName `
        --environment "Variables={SPRING_PROFILES_ACTIVE=lambda,DB_URL=$DbUrl,DB_USERNAME=$DbUsername,DB_PASSWORD=$DbPassword}" `
        --region $Region

    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Failed to update environment variables" -ForegroundColor Red
        exit 1
    }

    Write-Host "[SUCCESS] Environment variables updated" -ForegroundColor Green

} else {
    Write-Host ""
    Write-Host "[INFO] Creating new Lambda function..." -ForegroundColor Yellow
    Write-Host "[WARNING] Please ensure you have created an IAM role for Lambda" -ForegroundColor Yellow
    Write-Host "[WARNING] Role should have AWSLambdaBasicExecutionRole policy" -ForegroundColor Yellow
    Write-Host ""

    $roleName = Read-Host "Enter IAM Role ARN for Lambda (e.g., arn:aws:iam::123456789012:role/lambda-role)"

    aws lambda create-function `
        --function-name $FunctionName `
        --runtime java21 `
        --handler "com.hcs.patientService.handler.PatientLambdaHandler::handleRequest" `
        --role $roleName `
        --zip-file "fileb://$jarFile" `
        --timeout 30 `
        --memory-size 512 `
        --environment "Variables={SPRING_PROFILES_ACTIVE=lambda,DB_URL=$DbUrl,DB_USERNAME=$DbUsername,DB_PASSWORD=$DbPassword}" `
        --region $Region

    if ($LASTEXITCODE -ne 0) {
        Write-Host "[ERROR] Failed to create function" -ForegroundColor Red
        exit 1
    }

    Write-Host "[SUCCESS] Function created successfully" -ForegroundColor Green
}

Write-Host ""
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host "Deployment completed successfully!" -ForegroundColor Green
Write-Host "===============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Function Name: $FunctionName" -ForegroundColor Cyan
Write-Host "Region: $Region" -ForegroundColor Cyan
Write-Host "Handler: com.hcs.patientService.handler.PatientLambdaHandler::handleRequest" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "  1. Create API Gateway trigger in AWS Console" -ForegroundColor White
Write-Host "  2. Test the function with sample events" -ForegroundColor White
Write-Host "  3. Monitor logs in CloudWatch" -ForegroundColor White
Write-Host ""
Write-Host "To test the function:" -ForegroundColor Yellow
Write-Host "  aws lambda invoke --function-name $FunctionName --payload file://test-event.json response.json --region $Region" -ForegroundColor White
Write-Host ""

