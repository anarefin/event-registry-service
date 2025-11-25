# Local Development Setup Guide

Complete guide for running the Event Registry Service and Client Demo from your local machine command line.

## Prerequisites

### Required Software
- ✅ **Java 21** (JDK, not JRE)
- ✅ **Gradle 8.5+**
- ✅ **PostgreSQL 15+**
- ✅ **RabbitMQ 3.12+**

### Verify Installation

```bash
# Check Java version (must be 21+)
java -version

# Check Gradle
gradle --version

# Check PostgreSQL
psql --version

# Check RabbitMQ (if installed locally)
rabbitmq-server --version
```

---

## Step 1: Start PostgreSQL Database

### Option A: Using Docker (Recommended)

```bash
# Start PostgreSQL container
docker run -d \
  --name postgres-eventregistry \
  -e POSTGRES_DB=eventregistry \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15-alpine

# Verify it's running
docker ps | grep postgres

# Check logs
docker logs postgres-eventregistry
```

### Option B: Using Local PostgreSQL Installation

```bash
# Start PostgreSQL service (macOS with Homebrew)
brew services start postgresql@15

# Or on Linux
sudo systemctl start postgresql

# Create database
psql -U postgres -c "CREATE DATABASE eventregistry;"

# Verify connection
psql -U postgres -d eventregistry -c "SELECT version();"
```

### Verify Database Connection

```bash
# Test connection
psql -h localhost -p 5432 -U postgres -d eventregistry -c "SELECT 1;"
# Password: postgres
```

---

## Step 2: Start RabbitMQ

### Option A: Using Docker (Recommended)

```bash
# Start RabbitMQ with management plugin
docker run -d \
  --name rabbitmq-eventregistry \
  -p 5672:5672 \
  -p 15672:15672 \
  -e RABBITMQ_DEFAULT_USER=guest \
  -e RABBITMQ_DEFAULT_PASS=guest \
  rabbitmq:3.12-management-alpine

# Wait for RabbitMQ to start (30-60 seconds)
sleep 30

# Verify it's running
docker ps | grep rabbitmq

# Check logs
docker logs rabbitmq-eventregistry
```

### Option B: Using Local RabbitMQ Installation

```bash
# Start RabbitMQ service (macOS with Homebrew)
brew services start rabbitmq

# Or on Linux
sudo systemctl start rabbitmq-server

# Enable management plugin
rabbitmq-plugins enable rabbitmq_management
```

### Verify RabbitMQ

```bash
# Check API (wait until it responds)
curl -u guest:guest http://localhost:15672/api/overview

# Or open in browser
open http://localhost:15672
# Login: guest / guest
```

---

## Step 3: Start Event Registry Service

### Terminal 1: Event Registry Service

```bash
# Navigate to project root
cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo

# Clean and build
./gradlew clean build

# Run the application
./gradlew bootRun

# Alternative: Run the JAR directly
# ./gradlew bootJar
# java -jar build/libs/freemarker-demo-0.0.1-SNAPSHOT.jar
```

**Expected Output:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

...
Started EventRegistryApplication in 8.5 seconds
```

### Verify Service is Running

Open a new terminal:

```bash
# Health check
curl http://localhost:8080/actuator/health

# Expected response
{"status":"UP"}

# Check Swagger UI (optional)
open http://localhost:8080/swagger-ui.html
```

---

## Step 4: Generate SDKs Using Postman

### Import Postman Collection

1. Open Postman
2. Import `Event-Registry-Service.postman_collection.json`
3. Ensure base URL is set to `http://localhost:8080`

### Execute Workflow

**Step 4.1: Create Project**

Request: `1. Projects > Create Project - E-Commerce`

```json
{
  "name": "ecommerce-platform",
  "groupId": "com.example.ecommerce",
  "description": "E-commerce platform event management"
}
```

**Response:** Note the `id` (projectId) - automatically saved to Postman variables

**Step 4.2: Register Event**

Request: `2. Events > Register Event - Order Created`

```json
{
  "name": "order.created",
  "exchange": "ecommerce.orders",
  "routingKey": "order.created",
  "fanoutEnabled": false
}
```

**Step 4.3: Add Event Schema**

Request: `3. Event Versions > Add Event Version - Order Created v1.0.0`

This includes the complete JSON schema for OrderCreated event.

**Step 4.4: Generate Producer SDK**

Request: `4. SDK Generation > Generate Producer SDK`

```json
{
  "sdkType": "PRODUCER",
  "version": "1.0.0",
  "eventNames": ["order.created"]
}
```

**Response:**
```json
{
  "id": "...",
  "mavenCoordinates": "com.eventregistry.sdk:ecommerce-platform-producer-sdk:1.0.0",
  "sdkPath": "./generated-sdks/ecommerce-platform-producer-sdk-1.0.0",
  "status": "SUCCESS"
}
```

**Step 4.5: Generate Consumer SDK**

Request: `4. SDK Generation > Generate Consumer SDK`

```json
{
  "sdkType": "CONSUMER",
  "version": "1.0.0",
  "eventNames": ["order.created"]
}
```

---

## Step 5: Install Generated SDKs to Maven Local

### Terminal 2: Install Producer SDK

```bash
# Navigate to generated Producer SDK
cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo/generated-sdks/ecommerce-platform-producer-sdk-1.0.0

# Verify SDK structure
ls -la
# Should see: build.gradle, settings.gradle, src/, README.md

# Install to Maven Local
gradle publishToMavenLocal

# Expected output
# BUILD SUCCESSFUL in 5s
```

### Install Consumer SDK

```bash
# Navigate to generated Consumer SDK
cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo/generated-sdks/ecommerce-platform-consumer-sdk-1.0.0

# Install to Maven Local
gradle publishToMavenLocal

# Expected output
# BUILD SUCCESSFUL in 5s
```

### Verify Maven Local Installation

```bash
# Check Producer SDK
ls -la ~/.m2/repository/com/eventregistry/sdk/ecommerce-platform-producer-sdk/1.0.0/
# Should see: .jar, .pom files

# Check Consumer SDK
ls -la ~/.m2/repository/com/eventregistry/sdk/ecommerce-platform-consumer-sdk/1.0.0/
# Should see: .jar, .pom files
```

---

## Step 6: Configure Client Demo

### Update SdkConfiguration.java

Open `client-demo/src/main/java/com/example/clientdemo/config/SdkConfiguration.java`

**Add imports (replace 'ecommerceplatform' with your actual package):**

```java
import com.eventregistry.sdk.ecommerceplatform.config.PublisherConfig;
import com.eventregistry.sdk.ecommerceplatform.config.ConsumerConfig;
import com.eventregistry.sdk.ecommerceplatform.publisher.EventPublisher;
import com.eventregistry.sdk.ecommerceplatform.publisher.RabbitMQEventPublisher;
```

**Uncomment Producer Bean:**

```java
@Bean
public EventPublisher eventPublisher() {
    PublisherConfig config = PublisherConfig.builder()
            .host(host)
            .port(port)
            .username(username)
            .password(password)
            .virtualHost(virtualHost)
            .exchange(producerExchange)
            .routingKey(producerRoutingKey)
            .build();
    
    return new RabbitMQEventPublisher(config);
}
```

**Note:** The `build.gradle` already has the SDK dependencies uncommented (I see you've already done this! ✅)

### Verify Package Name

If unsure about the package name, check the generated SDK:

```bash
cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo/generated-sdks/ecommerce-platform-producer-sdk-1.0.0
find src -name "*.java" | head -3
```

Example output:
```
src/main/java/com/eventregistry/sdk/ecommerceplatform/config/PublisherConfig.java
src/main/java/com/eventregistry/sdk/ecommerceplatform/events/OrderCreated.java
```

Package name: `ecommerceplatform` (hyphens removed from project name)

---

## Step 7: Build and Run Client Demo

### Terminal 3: Client Demo Service

```bash
# Navigate to client-demo
cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo/client-demo

# Clean and build with fresh dependencies
./gradlew clean build --refresh-dependencies

# If build succeeds, run the application
./gradlew bootRun

# Alternative: Run JAR directly
# ./gradlew bootJar
# java -jar build/libs/client-demo-1.0.0.jar
```

**Expected Output:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.0)

...
Started ClientDemoApplication in 6.2 seconds
```

### Verify Client Demo is Running

Open a new terminal:

```bash
# Health check
curl http://localhost:8081/api/orders/health

# Expected response
Order service is running
```

---

## Step 8: Test the Complete Flow

### Import Client Postman Collection

1. Open Postman
2. Import `client-demo/Client-Demo.postman_collection.json`
3. Ensure base URL is set to `http://localhost:8081`

### Test Order Creation

**Request:** `Create Order - Basic`

```bash
# Or use curl
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-12345",
    "items": [
      {
        "productId": "PROD-001",
        "quantity": 2,
        "price": 29.99
      }
    ],
    "shippingAddress": {
      "street": "123 Main St",
      "city": "Springfield",
      "state": "IL",
      "zipCode": "62701",
      "country": "USA"
    }
  }'
```

**Expected Response:**
```json
{
  "orderId": "ORD-1732096200123",
  "status": "PENDING",
  "totalAmount": 59.98,
  "message": "Order created and event published successfully"
}
```

### Verify Event Publishing

Check **Terminal 3** (Client Demo logs):

```
INFO  c.e.clientdemo.service.OrderService : Publishing OrderCreated event for order: ORD-1732096200123
INFO  c.e.sdk.publisher.RabbitMQEventPublisher : Event published successfully
```

### Verify in RabbitMQ Management UI

```bash
# Open RabbitMQ Management
open http://localhost:15672
# Login: guest / guest
```

1. Go to **Exchanges** → Find `ecommerce.orders`
2. Click on the exchange
3. Check **Message rates** or **Bindings**
4. If you have a consumer, check **Queues** for messages

---

## Terminal Layout Summary

You'll need **3 terminals** running simultaneously:

```
Terminal 1: Event Registry Service
├── cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo
└── ./gradlew bootRun
    Port: 8080

Terminal 2: SDK Installation (one-time setup)
├── cd generated-sdks/[sdk-name]
└── gradle publishToMavenLocal
    (Can be closed after SDK installation)

Terminal 3: Client Demo Service
├── cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo/client-demo
└── ./gradlew bootRun
    Port: 8081
```

Plus background services:
- **PostgreSQL**: Port 5432 (Docker or local)
- **RabbitMQ**: Port 5672, Management UI: 15672 (Docker or local)

---

## Quick Start Script

Create a file `start-local.sh` in project root:

```bash
#!/bin/bash

echo "🚀 Starting Event Registry Local Environment..."

# Check if PostgreSQL is running
if ! pg_isready -h localhost -p 5432 > /dev/null 2>&1; then
    echo "❌ PostgreSQL is not running on port 5432"
    echo "   Start it with: docker run -d --name postgres-eventregistry -e POSTGRES_DB=eventregistry -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:15-alpine"
    exit 1
fi
echo "✅ PostgreSQL is running"

# Check if RabbitMQ is running
if ! curl -s -u guest:guest http://localhost:15672/api/overview > /dev/null 2>&1; then
    echo "❌ RabbitMQ is not running on port 5672/15672"
    echo "   Start it with: docker run -d --name rabbitmq-eventregistry -p 5672:5672 -p 15672:15672 rabbitmq:3.12-management-alpine"
    exit 1
fi
echo "✅ RabbitMQ is running"

# Start Event Registry Service
echo "📦 Starting Event Registry Service on port 8080..."
./gradlew bootRun
```

Make it executable:
```bash
chmod +x start-local.sh
```

---

## Troubleshooting

### Issue: Port Already in Use

**Error:** `Port 8080 is already in use`

**Solution:**
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or use a different port
SERVER_PORT=8090 ./gradlew bootRun
```

### Issue: PostgreSQL Connection Refused

**Error:** `Connection refused: localhost:5432`

**Solutions:**
```bash
# Check if PostgreSQL is running
pg_isready -h localhost -p 5432

# If using Docker, check container
docker ps | grep postgres

# Restart PostgreSQL Docker container
docker restart postgres-eventregistry

# Check logs
docker logs postgres-eventregistry
```

### Issue: RabbitMQ Connection Failed

**Error:** `Failed to connect to RabbitMQ`

**Solutions:**
```bash
# Check RabbitMQ status
curl -u guest:guest http://localhost:15672/api/overview

# If using Docker, check container
docker ps | grep rabbitmq

# Restart RabbitMQ container
docker restart rabbitmq-eventregistry

# Wait for RabbitMQ to fully start
sleep 30
```

### Issue: SDK Not Found During Build

**Error:** `Could not resolve: com.eventregistry.sdk:ecommerce-platform-producer-sdk:1.0.0`

**Solutions:**
```bash
# Verify SDK is in Maven Local
ls ~/.m2/repository/com/eventregistry/sdk/ecommerce-platform-producer-sdk/1.0.0/

# If not found, reinstall SDK
cd generated-sdks/ecommerce-platform-producer-sdk-1.0.0
gradle clean publishToMavenLocal

# Clear Gradle cache and rebuild
cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo/client-demo
./gradlew clean build --refresh-dependencies
```

### Issue: Class Not Found for SDK Classes

**Error:** `java.lang.ClassNotFoundException: com.eventregistry.sdk.ecommerceplatform.config.PublisherConfig`

**Solutions:**
1. Check package name in generated SDK:
   ```bash
   cd generated-sdks/ecommerce-platform-producer-sdk-1.0.0
   find src -name "PublisherConfig.java"
   ```

2. Update imports in `SdkConfiguration.java` with correct package name

3. Ensure SDK is on classpath:
   ```bash
   ./gradlew dependencies | grep ecommerce-platform
   ```

### Issue: Build Fails with Lombok Errors

**Error:** Lombok-related compilation errors

**Solutions:**
```bash
# Ensure Lombok is configured in IDE (if using IntelliJ/Eclipse)
# For IntelliJ: Enable Annotation Processing in Settings

# Clean and rebuild
./gradlew clean build --refresh-dependencies
```

---

## Cleanup Commands

### Stop All Services

```bash
# Stop Gradle processes
pkill -f gradle

# Stop Docker containers
docker stop postgres-eventregistry rabbitmq-eventregistry

# Remove Docker containers
docker rm postgres-eventregistry rabbitmq-eventregistry
```

### Clean Build Artifacts

```bash
# Event Registry Service
cd /Users/ahmadnaqibularefin/Cursors/freemarker-demo
./gradlew clean

# Client Demo
cd client-demo
./gradlew clean

# Remove generated SDKs
rm -rf generated-sdks/*
```

---

## Next Steps After Setup

1. ✅ **Generate more events**: Add payment, inventory, or user events
2. ✅ **Test consumer SDK**: Implement event listeners
3. ✅ **Monitor RabbitMQ**: Watch events in Management UI
4. ✅ **Version management**: Generate v1.1.0 with schema changes
5. ✅ **Integration tests**: Write tests for event flow

---

## Useful Commands Reference

```bash
# Check what's running on ports
lsof -i :8080  # Event Registry Service
lsof -i :8081  # Client Demo
lsof -i :5432  # PostgreSQL
lsof -i :5672  # RabbitMQ
lsof -i :15672 # RabbitMQ Management

# View logs in real-time
./gradlew bootRun | tee app.log

# Run with specific profile
./gradlew bootRun --args='--spring.profiles.active=dev'

# Build without tests
./gradlew build -x test

# Clean everything
./gradlew clean cleanBuildCache
```

---

**Ready to start? Follow the steps in order, and you'll have everything running locally! 🚀**

