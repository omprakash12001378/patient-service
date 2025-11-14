# Patient Service - AWS Lambda Implementation Summary

## ✅ Implementation Complete

The Patient Service has been successfully configured for AWS Lambda deployment with Spring Cloud Function integration.

## 📁 Files Created/Modified

### Configuration Files
1. **pom.xml** - Updated with AWS Lambda dependencies:
   - `aws-lambda-java-core` (1.2.3)
   - `aws-lambda-java-events` (3.11.3)
   - `spring-cloud-function-adapter-aws` (4.1.0)
   - `spring-cloud-function-context` (4.1.0)
   - Maven Shade Plugin configured for Lambda packaging

2. **application-lambda.yml** - Lambda-specific configuration:
   - Disabled web application type
   - Enabled lazy initialization
   - Configured database connection via environment variables
   - Disabled Eureka and Kafka for Lambda
   - Optimized connection pooling for Lambda

### Handler Classes

3. **PatientLambdaHandler.java** - Primary Spring Cloud Function handler
   - Path: `src/main/java/com/hcs/patientService/handler/PatientLambdaHandler.java`
   - Extends `SpringBootRequestHandler`
   - Handles API Gateway proxy events
   - Full Spring Boot integration

4. **SimpleLambdaHandler.java** - Backup basic handler (if needed)
   - Path: `src/main/java/com/hcs/patientService/handler/SimpleLambdaHandler.java`
   - Simple implementation without Spring dependencies
   - Can be used for troubleshooting

5. **LambdaConfiguration.java** - Spring Cloud Function configuration
   - Path: `src/main/java/com/hcs/patientService/config/LambdaConfiguration.java`
   - Defines Function beans for Lambda
   - Active only with `lambda` profile

### Deployment Files

6. **template.yaml** - AWS SAM deployment template
   - Defines Lambda function configuration
   - API Gateway integration
   - Environment variables
   - IAM roles and permissions

7. **build-lambda.bat** - Windows build script
   - Cleans and builds Lambda package
   - Creates shaded JAR for Lambda

8. **build-lambda.sh** - Linux/Mac build script
   - Same functionality as .bat version

9. **deploy-lambda.ps1** - PowerShell deployment script
   - Automated AWS Lambda deployment
   - Updates or creates Lambda function
   - Configures environment variables

### Test Files

10. **test-events/** - Lambda test event files:
    - `get-all-patients.json` - Test GET all patients
    - `get-patient-by-id.json` - Test GET patient by ID
    - `create-patient.json` - Test POST create patient

### Documentation

11. **AWS_LAMBDA_DEPLOYMENT.md** - Comprehensive deployment guide
    - Build instructions
    - Multiple deployment options (SAM, CLI, Console)
    - Configuration details
    - Troubleshooting guide

## 🏗️ Lambda Architecture

```
┌─────────────────┐
│  API Gateway    │
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────────┐
│   AWS Lambda Function               │
│  (patient-service)                  │
│                                     │
│  ┌───────────────────────────────┐ │
│  │  PatientLambdaHandler         │ │
│  │  (Spring Boot Request Handler)│ │
│  └───────────────┬───────────────┘ │
│                  │                  │
│  ┌───────────────▼───────────────┐ │
│  │  Spring Boot Application      │ │
│  │  - Controllers                │ │
│  │  - Services                   │ │
│  │  - Repositories               │ │
│  └───────────────┬───────────────┘ │
└──────────────────┼──────────────────┘
                   │
                   ▼
         ┌─────────────────┐
         │   AWS RDS/DB    │
         └─────────────────┘
```

## 🚀 Quick Start

### 1. Build the Lambda Package

**Windows:**
```batch
cd backend\patientService
build-lambda.bat
```

**Linux/Mac:**
```bash
cd backend/patientService
chmod +x build-lambda.sh
./build-lambda.sh
```

**Manual:**
```bash
mvn clean package
```

This creates: `target/patientService-0.0.1-SNAPSHOT-aws.jar`

### 2. Deploy to AWS Lambda

#### Option A: Using SAM (Recommended)

```bash
sam build
sam deploy --guided
```

#### Option B: Using PowerShell Script

```powershell
.\deploy-lambda.ps1 -Region us-east-1
```

#### Option C: Using AWS CLI

```bash
# Create function (first time)
aws lambda create-function \
  --function-name patient-service \
  --runtime java21 \
  --handler com.hcs.patientService.handler.PatientLambdaHandler::handleRequest \
  --role arn:aws:iam::YOUR_ACCOUNT_ID:role/lambda-role \
  --zip-file fileb://target/patientService-0.0.1-SNAPSHOT-aws.jar \
  --timeout 30 \
  --memory-size 512 \
  --environment Variables="{SPRING_PROFILES_ACTIVE=lambda,DB_URL=jdbc:mysql://YOUR_RDS:3306/patientdb,DB_USERNAME=admin,DB_PASSWORD=yourpassword}"

# Update function (subsequent deployments)
aws lambda update-function-code \
  --function-name patient-service \
  --zip-file fileb://target/patientService-0.0.1-SNAPSHOT-aws.jar
```

#### Option D: AWS Console

1. Open AWS Lambda Console
2. Create new function or update existing
3. Upload `target/patientService-0.0.1-SNAPSHOT-aws.jar`
4. Set handler: `com.hcs.patientService.handler.PatientLambdaHandler::handleRequest`
5. Set runtime: Java 21
6. Configure environment variables (see below)
7. Create API Gateway trigger

### 3. Configure Environment Variables

Set these in Lambda configuration:

| Variable | Value | Example |
|----------|-------|---------|
| `SPRING_PROFILES_ACTIVE` | `lambda` | `lambda` |
| `DB_URL` | RDS JDBC URL | `jdbc:mysql://mydb.xxx.rds.amazonaws.com:3306/patientdb` |
| `DB_USERNAME` | Database user | `admin` |
| `DB_PASSWORD` | Database password | `SecurePass123` |

### 4. Test the Function

**Using AWS CLI:**
```bash
aws lambda invoke \
  --function-name patient-service \
  --payload file://test-events/get-all-patients.json \
  response.json

cat response.json
```

**Using API Gateway:**
```bash
curl https://YOUR_API_GATEWAY_URL/Prod/api/patients
```

## 📋 Lambda Function Settings

- **Runtime:** Java 21
- **Handler:** `com.hcs.patientService.handler.PatientLambdaHandler::handleRequest`
- **Memory:** 512 MB (adjustable: 256 MB - 10 GB)
- **Timeout:** 30 seconds (adjustable: up to 15 minutes)
- **Architecture:** x86_64

## 🔧 Dependencies Added

```xml
<!-- AWS Lambda Core -->
<dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>aws-lambda-java-core</artifactId>
    <version>1.2.3</version>
</dependency>

<!-- AWS Lambda Events -->
<dependency>
    <groupId>com.amazonaws</groupId>
    <artifactId>aws-lambda-java-events</artifactId>
    <version>3.11.3</version>
</dependency>

<!-- Spring Cloud Function AWS Adapter -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-function-adapter-aws</artifactId>
    <version>4.1.0</version>
</dependency>

<!-- Spring Cloud Function Context -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-function-context</artifactId>
    <version>4.1.0</version>
</dependency>
```

## 🛠️ Build Plugins

### Maven Shade Plugin
- Creates fat JAR with all dependencies
- Configured for Spring Boot and AWS Lambda
- Merges Spring handlers, schemas, and factories
- Output: `*-aws.jar` classifier

## 📊 Lambda Optimizations

1. **Lazy Initialization:** Enabled to reduce cold start time
2. **No Web Server:** Web application type set to `none`
3. **Minimal Connection Pool:** HikariCP configured for 1-2 connections
4. **Disabled Services:** Eureka and Kafka disabled in Lambda profile
5. **Shaded JAR:** All dependencies bundled for faster deployment

## 🔍 Troubleshooting

### Issue: "Handler not found"
**Solution:** Verify handler path is exact:
```
com.hcs.patientService.handler.PatientLambdaHandler::handleRequest
```

### Issue: "Class not found"
**Solution:** 
1. Ensure build was successful
2. Check JAR contains the class:
```bash
jar tf target/patientService-0.0.1-SNAPSHOT-aws.jar | grep PatientLambdaHandler
```

### Issue: Dependencies not resolving in IDE
**Solution:**
1. Reload Maven project (IntelliJ: Ctrl+Shift+O, Eclipse: Alt+F5)
2. Run: `mvn dependency:resolve`
3. Invalidate caches and restart IDE

### Issue: Database connection timeout
**Solution:**
1. Ensure Lambda is in same VPC as RDS
2. Configure security groups properly
3. Check NAT Gateway for outbound internet access
4. Increase timeout in Lambda configuration

### Issue: Cold start is slow
**Solutions:**
- Enable Provisioned Concurrency
- Reduce JAR size by removing unused dependencies
- Consider using GraalVM native image (advanced)
- Increase memory allocation (more memory = more CPU)

## 📈 Performance Metrics

Expected performance:
- **Cold Start:** 8-15 seconds (first invocation)
- **Warm Start:** 50-200 ms (subsequent invocations)
- **Memory Usage:** 300-500 MB
- **Package Size:** ~70-100 MB

## 💰 Cost Estimation

Approximate monthly costs (100,000 requests, avg 1s duration):
- **Lambda Compute:** ~$0.83
- **Lambda Requests:** ~$0.20
- **API Gateway:** ~$0.35
- **RDS (t3.micro):** ~$15-25
- **Data Transfer:** ~$1-5

**Total:** ~$18-32/month

## 🔐 Security Considerations

1. **IAM Roles:** Use least-privilege principle
2. **VPC:** Deploy Lambda in private subnet with NAT Gateway
3. **Secrets:** Use AWS Secrets Manager or Parameter Store for DB credentials
4. **API Gateway:** Enable API keys, usage plans, and throttling
5. **Encryption:** Enable encryption at rest and in transit
6. **WAF:** Consider AWS WAF for API protection

## 🚧 Known Limitations

1. **Maximum Timeout:** 15 minutes
2. **Package Size:** 50 MB (direct upload), 250 MB (with layers)
3. **Temporary Storage:** 512 MB in `/tmp`
4. **Environment Variables:** 4 KB total
5. **Concurrent Executions:** 1000 (default, can request increase)

## 📚 Additional Resources

- [AWS Lambda Java Documentation](https://docs.aws.amazon.com/lambda/latest/dg/lambda-java.html)
- [Spring Cloud Function](https://spring.io/projects/spring-cloud-function)
- [AWS SAM Documentation](https://docs.aws.amazon.com/serverless-application-model/)
- Full deployment guide: `AWS_LAMBDA_DEPLOYMENT.md`

## ✨ Next Steps

1. ✅ Build Lambda package
2. ✅ Deploy to AWS Lambda
3. 🔲 Configure API Gateway
4. 🔲 Set up CloudWatch monitoring
5. 🔲 Configure CloudWatch alarms
6. 🔲 Set up X-Ray tracing
7. 🔲 Implement CI/CD pipeline
8. 🔲 Load testing and optimization

## 🤝 Support

For issues or questions:
1. Check CloudWatch Logs for errors
2. Review `AWS_LAMBDA_DEPLOYMENT.md` for detailed troubleshooting
3. Contact the development team

---

**Last Updated:** November 14, 2025
**Version:** 1.0.0
**Status:** ✅ Ready for Deployment

