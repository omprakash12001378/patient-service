# Patient Service - AWS Configuration Update

## ✅ Configuration Updated Successfully

The Patient Service has been updated with AWS RDS database and Railway Kafka configurations.

## 🔄 Changes Applied

### 1. Database Configuration (application.yaml)

**Updated:**
```yaml
datasource:
  url: jdbc:mysql://userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com:3306/hcs_patient_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
  username: root
  password: Prakash12
```

**Details:**
- **Host:** userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com
- **Port:** 3306
- **Database:** hcs_patient_db
- **Region:** eu-north-1 (Stockholm)
- **Auto-create:** Enabled
- **SSL:** Disabled
- **Timezone:** UTC

### 2. Kafka Configuration (application.yaml)

**Updated:**
```yaml
kafka:
  bootstrap-servers: kafka-broker.railway.internal:9092
  consumer:
    group-id: notification-service-group
    auto-offset-reset: earliest
    key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
    value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
    enable-auto-commit: false
    properties:
      spring.json.trusted.packages: "com.hcs.notificationService.kafka"
  producer:
    key-serializer: org.apache.kafka.common.serialization.StringSerializer
    value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
  listener:
    ack-mode: manual-immediate
```

**Details:**
- **Broker:** kafka-broker.railway.internal:9092
- **Consumer Group:** notification-service-group
- **Auto-commit:** Disabled (manual acknowledgment)
- **Offset Reset:** earliest
- **ACK Mode:** manual-immediate
- **Trusted Packages:** com.hcs.notificationService.kafka

### 3. Lambda Configuration (application-lambda.yml)

**Updated Default Values:**
```yaml
datasource:
  url: ${DB_URL:jdbc:mysql://userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com:3306/hcs_patient_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true}
  username: ${DB_USERNAME:root}
  password: ${DB_PASSWORD:Prakash12}
```

### 4. SAM Template (template.yaml)

**Updated Parameters:**
- DatabaseUrl default: AWS RDS endpoint
- DatabaseUsername default: root
- DatabasePassword default: Prakash12

### 5. SAM Config (samconfig.toml)

**Updated Parameter Overrides:**
- Matches the AWS RDS configuration
- Ready for deployment

## 📋 Files Modified

1. ✅ `src/main/resources/application.yaml` - Main configuration
2. ✅ `src/main/resources/application-lambda.yml` - Lambda profile
3. ✅ `template.yaml` - SAM deployment template
4. ✅ `samconfig.toml` - SAM configuration

## 🔐 Security Considerations

### Current Setup:
- ⚠️ **Passwords in plain text** - Acceptable for development
- ⚠️ **SSL disabled** - For testing purposes

### Production Recommendations:
1. **Use AWS Secrets Manager** for database credentials:
   ```yaml
   datasource:
     url: ${DB_URL}
     username: ${DB_USERNAME}
     password: ${DB_PASSWORD}
   ```

2. **Enable SSL** for database connections:
   ```
   ?useSSL=true&requireSSL=true
   ```

3. **Use Environment Variables** in production:
   ```bash
   export DB_URL="jdbc:mysql://..."
   export DB_USERNAME="root"
   export DB_PASSWORD="SecurePassword123"
   ```

4. **Configure IAM Authentication** for RDS (optional):
   - More secure than passwords
   - Eliminates password management

## 🌐 Network Configuration

### Database Access:
- **Endpoint:** userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com
- **Region:** EU North 1 (Stockholm)
- **Port:** 3306 (MySQL default)
- **Public Access:** Configured (ensure security groups allow access)

### Kafka Access:
- **Broker:** kafka-broker.railway.internal:9092
- **Network:** Railway internal network
- **Note:** Service must be deployed on Railway to access internal network

## 🚀 Deployment Notes

### For Local Development:
- Database: ✅ Connects to AWS RDS
- Kafka: ⚠️ Requires VPN/tunnel to Railway internal network
  - Alternative: Use Railway's public Kafka endpoint if available

### For AWS Lambda Deployment:
- Database: ✅ Configure Lambda in same VPC or use public RDS endpoint
- Kafka: ⚠️ Lambda cannot access Railway internal network
  - **Solution:** Deploy Kafka on AWS (MSK, EC2, or ECS)

### For Railway Deployment:
- Database: ✅ Works with AWS RDS
- Kafka: ✅ Access to internal network

## 🧪 Testing the Configuration

### 1. Test Database Connection:
```bash
# From local machine or EC2
mysql -h userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com -u root -pPrakash12 -P 3306 hcs_patient_db
```

### 2. Test Application Startup:
```bash
cd backend/patientService
mvn spring-boot:run
```

Check logs for:
- ✅ Database connection successful
- ✅ Kafka broker connection
- ✅ Eureka registration

### 3. Test Endpoints:
```bash
# Health check
curl http://localhost:8083/actuator/health

# Get all patients
curl http://localhost:8083/api/patients
```

## 📊 Configuration Comparison

| Component | Development | Lambda | Production |
|-----------|-------------|--------|------------|
| Database | AWS RDS (eu-north-1) | AWS RDS (eu-north-1) | AWS RDS (SSL enabled) |
| Kafka | Railway Internal | AWS MSK/Alternative | AWS MSK/Kafka Cluster |
| Eureka | EC2 eu-north-1 | Disabled | AWS ECS/EC2 |
| Port | 8083 | N/A (API Gateway) | Load Balancer |

## ⚙️ Environment Variables (Production)

For production deployment, use these environment variables:

```bash
# Database
export DB_URL="jdbc:mysql://userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com:3306/hcs_patient_db?createDatabaseIfNotExist=true&useSSL=true&serverTimezone=UTC&allowPublicKeyRetrieval=true"
export DB_USERNAME="root"
export DB_PASSWORD="Prakash12"

# Kafka
export KAFKA_BOOTSTRAP_SERVERS="kafka-broker.railway.internal:9092"

# Eureka
export EUREKA_URL="http://ec2-13-51-107-50.eu-north-1.compute.amazonaws.com:8761/eureka/"

# Spring Profile
export SPRING_PROFILES_ACTIVE="prod"
```

## 🔍 Troubleshooting

### Database Connection Issues:

1. **Cannot connect to RDS:**
   - Check RDS security group allows inbound on port 3306
   - Verify RDS is publicly accessible (if needed)
   - Check VPC and subnet configuration
   - Verify credentials are correct

2. **Authentication failed:**
   - Confirm username and password
   - Check MySQL user privileges
   - Verify user can connect from your IP

### Kafka Connection Issues:

1. **Cannot connect to Railway Kafka:**
   - Ensure service is deployed on Railway network
   - Check Kafka broker is running
   - Verify internal DNS resolution
   - Use public endpoint if available

2. **Message serialization errors:**
   - Verify trusted packages configuration
   - Check JSON serializer/deserializer setup
   - Confirm message format matches expectations

## 📝 Next Steps

1. ✅ Configuration files updated
2. 🔲 Test local connection to AWS RDS
3. 🔲 Deploy to Railway/AWS
4. 🔲 Configure Kafka for production
5. 🔲 Set up monitoring and logging
6. 🔲 Implement security best practices
7. 🔲 Configure SSL for database
8. 🔲 Set up AWS Secrets Manager

## 📚 Related Documentation

- Main deployment guide: `AWS_LAMBDA_DEPLOYMENT.md`
- Implementation summary: `LAMBDA_IMPLEMENTATION_SUMMARY.md`
- AWS RDS Documentation: https://docs.aws.amazon.com/rds/
- Railway Documentation: https://docs.railway.app/

---

**Last Updated:** November 14, 2025
**Status:** ✅ Configuration Updated
**Environment:** AWS RDS (eu-north-1) + Railway Kafka

