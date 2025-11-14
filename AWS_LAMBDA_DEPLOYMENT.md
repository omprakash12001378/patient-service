# Patient Service - AWS Lambda Deployment Guide

## Overview
This guide explains how to deploy the Patient Service as an AWS Lambda function using Spring Cloud Function.

## Prerequisites
- AWS CLI installed and configured
- AWS SAM CLI installed (optional, for SAM deployment)
- Maven installed
- Java 21 JDK
- AWS Account with appropriate permissions

## Architecture
- **Runtime**: Java 21
- **Framework**: Spring Boot 3.4.0 + Spring Cloud Function
- **Handler**: `com.hcs.patientService.handler.PatientLambdaHandler`
- **Event Type**: API Gateway Proxy Integration

## Build Instructions

### 1. Build the Lambda-ready JAR

```bash
cd backend/patientService
mvn clean package
```

This creates two JARs in the `target` folder:
- `patientService-0.0.1-SNAPSHOT.jar` - Standard Spring Boot JAR
- `patientService-0.0.1-SNAPSHOT-aws.jar` - AWS Lambda optimized JAR (shaded)

### 2. Verify the Build

Check that the AWS-optimized JAR exists:
```bash
ls -lh target/patientService-0.0.1-SNAPSHOT-aws.jar
```

## Deployment Options

### Option 1: Deploy with AWS SAM (Recommended)

1. **Build and Deploy**:
```bash
sam build
sam deploy --guided
```

2. **Follow the prompts**:
   - Stack Name: `patient-service-stack`
   - AWS Region: Your preferred region
   - Provide database credentials
   - Confirm changes before deploy
   - Allow SAM CLI IAM role creation

3. **Get the API endpoint**:
```bash
sam list endpoints --stack-name patient-service-stack
```

### Option 2: Deploy with AWS CLI

1. **Create execution role** (if not exists):
```bash
aws iam create-role --role-name lambda-patient-service-role \
  --assume-role-policy-document '{
    "Version": "2012-10-17",
    "Statement": [{
      "Effect": "Allow",
      "Principal": {"Service": "lambda.amazonaws.com"},
      "Action": "sts:AssumeRole"
    }]
  }'

aws iam attach-role-policy --role-name lambda-patient-service-role \
  --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole
```

2. **Create Lambda function**:
```bash
aws lambda create-function \
  --function-name patient-service \
  --runtime java21 \
  --handler com.hcs.patientService.handler.PatientLambdaHandler::handleRequest \
  --role arn:aws:iam::YOUR_ACCOUNT_ID:role/lambda-patient-service-role \
  --zip-file fileb://target/patientService-0.0.1-SNAPSHOT-aws.jar \
  --timeout 30 \
  --memory-size 512 \
  --environment Variables="{SPRING_PROFILES_ACTIVE=lambda,DB_URL=jdbc:mysql://YOUR_RDS:3306/patientdb,DB_USERNAME=admin,DB_PASSWORD=yourpassword}"
```

3. **Update function (for redeployment)**:
```bash
aws lambda update-function-code \
  --function-name patient-service \
  --zip-file fileb://target/patientService-0.0.1-SNAPSHOT-aws.jar
```

4. **Create API Gateway**:
```bash
# Create REST API
aws apigateway create-rest-api --name patient-service-api

# Create resources and integrate with Lambda
# (Detailed steps omitted - use AWS Console or SAM for easier setup)
```

### Option 3: Upload to AWS Console

1. Navigate to AWS Lambda Console
2. Click "Create function"
3. Choose "Author from scratch"
4. Configure:
   - Function name: `patient-service`
   - Runtime: Java 21
   - Architecture: x86_64
5. Click "Create function"
6. Upload `target/patientService-0.0.1-SNAPSHOT-aws.jar`
7. Set Handler: `com.hcs.patientService.handler.PatientLambdaHandler::handleRequest`
8. Configure environment variables:
   - `SPRING_PROFILES_ACTIVE=lambda`
   - `DB_URL=jdbc:mysql://YOUR_RDS:3306/patientdb`
   - `DB_USERNAME=your_username`
   - `DB_PASSWORD=your_password`
9. Increase timeout to 30 seconds
10. Set memory to 512 MB
11. Create API Gateway trigger

## Environment Variables

Configure these environment variables in Lambda:

| Variable | Description | Example |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `lambda` |
| `DB_URL` | Database JDBC URL | `jdbc:mysql://rds.region.amazonaws.com:3306/patientdb` |
| `DB_USERNAME` | Database username | `admin` |
| `DB_PASSWORD` | Database password | `SecurePassword123` |

## Database Configuration

### Using AWS RDS

1. **Create RDS MySQL instance** in the same VPC
2. **Configure Lambda VPC access**:
   - Add Lambda to same VPC as RDS
   - Configure security groups to allow Lambda → RDS traffic
   - Ensure Lambda has NAT Gateway access if internet is needed

3. **Update environment variables** with RDS endpoint

### Using Aurora Serverless

For better cold start performance and cost optimization:
```bash
# Use Aurora Serverless Data API (no VPC needed)
# Update application to use RDS Data API SDK
```

## Testing

### Test the Lambda function directly:

```bash
aws lambda invoke \
  --function-name patient-service \
  --payload '{"httpMethod":"GET","path":"/api/patients","headers":{},"body":null}' \
  response.json

cat response.json
```

### Test via API Gateway:

```bash
curl https://YOUR_API_GATEWAY_URL/Prod/api/patients
```

## Monitoring

### View Logs:
```bash
aws logs tail /aws/lambda/patient-service --follow
```

### View Metrics in CloudWatch:
- Invocations
- Duration
- Errors
- Throttles

## Performance Optimization

### Cold Start Reduction:
1. **Provisioned Concurrency**: Keep instances warm
   ```bash
   aws lambda put-provisioned-concurrency-config \
     --function-name patient-service \
     --provisioned-concurrent-executions 1
   ```

2. **Lazy Initialization**: Already enabled in `application-lambda.yml`

3. **SnapStart**: Enable for Java 11+ (Java 21 support coming soon)

### Memory Optimization:
- Monitor actual memory usage in CloudWatch
- Adjust between 512MB - 3GB based on usage
- More memory = faster CPU = potentially faster execution

## Costs

Approximate costs:
- Lambda: $0.20 per 1M requests + compute time
- API Gateway: $3.50 per 1M requests
- RDS: Varies by instance type ($15-500/month)
- Data Transfer: Varies

## Troubleshooting

### Handler Not Found Error:
- Verify handler path: `com.hcs.patientService.handler.PatientLambdaHandler::handleRequest`
- Check JAR contains the class: `jar tf target/patientService-0.0.1-SNAPSHOT-aws.jar | grep PatientLambdaHandler`

### Timeout Errors:
- Increase Lambda timeout (max 15 minutes)
- Optimize database queries
- Enable connection pooling

### Database Connection Errors:
- Verify Lambda is in correct VPC
- Check security group rules
- Verify RDS is accessible
- Test database connectivity

### Memory Errors:
- Increase Lambda memory allocation
- Check for memory leaks
- Review heap dump in CloudWatch Logs

## Rollback

If deployment fails:
```bash
# SAM
sam deploy --stack-name patient-service-stack --no-confirm-changeset

# AWS CLI
aws lambda update-function-code \
  --function-name patient-service \
  --zip-file fileb://target/patientService-0.0.1-SNAPSHOT-aws-PREVIOUS.jar
```

## CI/CD Integration

### GitHub Actions Example:
```yaml
- name: Build Lambda Package
  run: mvn clean package
  
- name: Deploy to Lambda
  run: |
    aws lambda update-function-code \
      --function-name patient-service \
      --zip-file fileb://target/patientService-0.0.1-SNAPSHOT-aws.jar
```

## Next Steps

1. Set up CloudWatch alarms for errors and latency
2. Configure API Gateway custom domain
3. Implement API Gateway usage plans and API keys
4. Set up AWS X-Ray for distributed tracing
5. Configure AWS WAF for API protection
6. Set up CI/CD pipeline for automated deployments

## Support

For issues or questions:
- Check CloudWatch Logs for detailed error messages
- Review AWS Lambda and Spring Cloud Function documentation
- Contact the development team

---

**Last Updated**: November 2025
**Version**: 1.0.0

