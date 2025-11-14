# 🚀 Patient Service - Quick Reference

## 📋 Essential Commands

### Build Lambda Package
```batch
build-lambda.bat
```

### Deploy to AWS
```powershell
.\deploy-lambda.ps1 -Region eu-north-1
```

### Verify Configuration
```batch
verify-config.bat
```

### Test Locally
```bash
mvn spring-boot:run
```

---

## 🔑 Key Configuration

### Database (AWS RDS)
```
Host: userdbhcs.cvmsgs4e8tp2.eu-north-1.rds.amazonaws.com
Port: 3306
DB: hcs_patient_db
User: root
Pass: Prakash12
```

### Kafka (Railway)
```
Broker: kafka-broker.railway.internal:9092
Group: notification-service-group
```

### Lambda Handler
```
com.hcs.patientService.handler.PatientLambdaHandler::handleRequest
```

---

## 📁 Key Files

| File | Purpose |
|------|---------|
| `application.yaml` | Main config (RDS + Kafka) |
| `application-lambda.yml` | Lambda profile |
| `template.yaml` | SAM deployment |
| `pom.xml` | Maven deps |
| `build-lambda.bat` | Build script |
| `deploy-lambda.ps1` | Deploy script |

---

## ✅ Quick Checklist

- [x] AWS RDS configured
- [x] Railway Kafka configured
- [x] Lambda handler created
- [x] Build scripts ready
- [x] Deployment scripts ready
- [x] Test events created
- [x] Documentation complete

---

## 📚 Documentation

1. `COMPLETE_SUMMARY.md` - Full overview
2. `AWS_LAMBDA_DEPLOYMENT.md` - Deployment guide
3. `AWS_CONFIG_UPDATE.md` - Config details
4. `LAMBDA_IMPLEMENTATION_SUMMARY.md` - Technical details

---

## 🎯 Deployment Options

### Option 1: SAM
```bash
sam deploy --guided
```

### Option 2: PowerShell
```powershell
.\deploy-lambda.ps1
```

### Option 3: AWS Console
Upload: `target/patientService-0.0.1-SNAPSHOT-aws.jar`

---

**Status:** ✅ READY  
**Version:** 1.0.0  
**Date:** Nov 14, 2025

