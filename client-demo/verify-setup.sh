#!/bin/bash

# Client Demo Setup Verification Script
# Checks prerequisites and configuration before running the application

set -e

echo "================================================"
echo "Client Demo Setup Verification"
echo "================================================"
echo ""

# Color codes for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check counters
PASS=0
FAIL=0
WARN=0

# Function to print status
print_status() {
    if [ "$1" == "PASS" ]; then
        echo -e "${GREEN}✓${NC} $2"
        ((PASS++))
    elif [ "$1" == "FAIL" ]; then
        echo -e "${RED}✗${NC} $2"
        ((FAIL++))
    elif [ "$1" == "WARN" ]; then
        echo -e "${YELLOW}⚠${NC} $2"
        ((WARN++))
    else
        echo "  $2"
    fi
}

echo "1. Checking Java..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -ge 21 ]; then
        print_status "PASS" "Java $JAVA_VERSION found (required: 21+)"
    else
        print_status "FAIL" "Java $JAVA_VERSION found but version 21+ required"
    fi
else
    print_status "FAIL" "Java not found in PATH"
fi
echo ""

echo "2. Checking Gradle..."
if [ -f "./gradlew" ]; then
    print_status "PASS" "Gradle wrapper found"
    if [ -x "./gradlew" ]; then
        print_status "PASS" "Gradle wrapper is executable"
    else
        print_status "FAIL" "Gradle wrapper is not executable (run: chmod +x gradlew)"
    fi
else
    print_status "FAIL" "Gradle wrapper not found"
fi
echo ""

echo "3. Checking RabbitMQ..."
if command -v docker &> /dev/null; then
    if docker ps | grep -q rabbitmq; then
        print_status "PASS" "RabbitMQ container is running"
        RABBITMQ_PORT=$(docker port $(docker ps -q -f name=rabbitmq) 2>/dev/null | grep 5672 | cut -d':' -f2 | head -1)
        if [ ! -z "$RABBITMQ_PORT" ]; then
            print_status "PASS" "RabbitMQ port 5672 is exposed"
        fi
    else
        print_status "WARN" "RabbitMQ container not found. Start it with:"
        echo "       docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management"
    fi
else
    print_status "WARN" "Docker not found. Cannot check RabbitMQ status"
fi
echo ""

echo "4. Checking project files..."
if [ -f "build.gradle" ]; then
    print_status "PASS" "build.gradle found"
    
    # Check if SDK dependencies are configured
    if grep -q "com.eventregistry.sdk" build.gradle; then
        print_status "PASS" "SDK dependencies configured in build.gradle"
    else
        print_status "WARN" "SDK dependencies not yet configured in build.gradle"
        echo "       Add: implementation 'com.eventregistry.sdk:your-project-producer-sdk:1.0.0'"
        echo "       Add: implementation 'com.eventregistry.sdk:your-project-consumer-sdk:1.0.0'"
    fi
else
    print_status "FAIL" "build.gradle not found"
fi

if [ -f "src/main/resources/application.yml" ]; then
    print_status "PASS" "application.yml found"
else
    print_status "FAIL" "application.yml not found"
fi

if [ -f "src/main/java/com/example/clientdemo/ClientDemoApplication.java" ]; then
    print_status "PASS" "Main application class found"
else
    print_status "FAIL" "Main application class not found"
fi
echo ""

echo "5. Checking Maven Local for SDKs..."
if [ -d "$HOME/.m2/repository/com/eventregistry/sdk" ]; then
    SDK_COUNT=$(find "$HOME/.m2/repository/com/eventregistry/sdk" -name "*.jar" 2>/dev/null | wc -l)
    if [ "$SDK_COUNT" -gt 0 ]; then
        print_status "PASS" "Found $SDK_COUNT SDK JAR(s) in Maven Local"
        echo "       SDKs found:"
        find "$HOME/.m2/repository/com/eventregistry/sdk" -name "*.jar" 2>/dev/null | while read jar; do
            echo "         - $(basename $(dirname $(dirname $jar)))"
        done | sort -u
    else
        print_status "WARN" "No SDK JARs found in Maven Local"
    fi
else
    print_status "WARN" "SDK directory not found in Maven Local"
    echo "       Generate SDKs using Event Registry Service first"
fi
echo ""

echo "6. Checking configuration files..."
CONFIG_FILES=(
    "src/main/java/com/example/clientdemo/config/SdkConfiguration.java"
    "src/main/java/com/example/clientdemo/service/OrderService.java"
    "src/main/java/com/example/clientdemo/listener/OrderEventListener.java"
    "src/main/java/com/example/clientdemo/service/ConsumerService.java"
)

for file in "${CONFIG_FILES[@]}"; do
    if [ -f "$file" ]; then
        if grep -q "Uncomment after generating" "$file"; then
            print_status "WARN" "$(basename $file) has commented SDK code (needs activation)"
        else
            print_status "PASS" "$(basename $file) found"
        fi
    else
        print_status "FAIL" "$(basename $file) not found"
    fi
done
echo ""

echo "================================================"
echo "Summary"
echo "================================================"
echo -e "Passed:   ${GREEN}$PASS${NC}"
echo -e "Warnings: ${YELLOW}$WARN${NC}"
echo -e "Failed:   ${RED}$FAIL${NC}"
echo ""

if [ $FAIL -eq 0 ] && [ $WARN -eq 0 ]; then
    echo -e "${GREEN}✓ All checks passed! You're ready to run the application.${NC}"
    echo ""
    echo "Run: ./gradlew bootRun"
elif [ $FAIL -eq 0 ]; then
    echo -e "${YELLOW}⚠ Setup is mostly ready but there are warnings.${NC}"
    echo "Review the warnings above and follow the suggestions."
    echo ""
    echo "The application may run without SDKs, but event publishing/consuming will be disabled."
else
    echo -e "${RED}✗ Setup has critical issues that must be fixed.${NC}"
    echo "Review the failed checks above and fix them before running."
    exit 1
fi
echo ""
echo "Documentation:"
echo "  - Full guide: README.md"
echo "  - Quick start: QUICKSTART.md"
echo "  - Test requests: sample-requests.http"
echo ""

