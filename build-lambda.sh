#!/bin/bash

# Patient Service AWS Lambda Build Script
# This script builds the Lambda-ready JAR package

echo "==============================================="
echo "Patient Service - AWS Lambda Build"
echo "==============================================="

# Set colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Navigate to patient service directory
cd "$(dirname "$0")"

echo -e "${YELLOW}Step 1: Cleaning previous builds...${NC}"
mvn clean
if [ $? -ne 0 ]; then
    echo -e "${RED}Build clean failed!${NC}"
    exit 1
fi

echo -e "${YELLOW}Step 2: Building Lambda package...${NC}"
mvn package -DskipTests
if [ $? -ne 0 ]; then
    echo -e "${RED}Build failed!${NC}"
    exit 1
fi

echo -e "${YELLOW}Step 3: Verifying build artifacts...${NC}"
if [ -f "target/patientService-0.0.1-SNAPSHOT-aws.jar" ]; then
    echo -e "${GREEN}✓ AWS Lambda JAR created successfully${NC}"
    ls -lh target/patientService-0.0.1-SNAPSHOT-aws.jar
else
    echo -e "${RED}✗ AWS Lambda JAR not found!${NC}"
    exit 1
fi

echo -e "${GREEN}===============================================${NC}"
echo -e "${GREEN}Build completed successfully!${NC}"
echo -e "${GREEN}===============================================${NC}"
echo ""
echo "Lambda JAR location: target/patientService-0.0.1-SNAPSHOT-aws.jar"
echo ""
echo "Next steps:"
echo "  1. Deploy with SAM: sam deploy --guided"
echo "  2. Or upload JAR to AWS Lambda Console"
echo "  3. Set handler: com.hcs.patientService.handler.PatientLambdaHandler::handleRequest"
echo ""

