# SDK Generation and Usage Guide

This guide walks you through generating SDKs from the Event Registry Service and integrating them into client applications.

## Table of Contents
- [Overview](#overview)
- [Prerequisites](#prerequisites)
- [Part 1: Generate SDKs Using Postman](#part-1-generate-sdks-using-postman)
- [Part 2: Install SDK to Maven Local](#part-2-install-sdk-to-maven-local)
- [Part 3: Integrate SDK into Client Application](#part-3-integrate-sdk-into-client-application)
- [Part 4: Test Client Application](#part-4-test-client-application)
- [Troubleshooting](#troubleshooting)

## Overview

The Event Registry Service generates type-safe Java SDKs for event-driven architectures. This guide demonstrates:
1. **SDK Generation**: Create Producer and Consumer SDKs via REST API
2. **Local Installation**: Publish SDKs to Maven Local repository
3. **Client Integration**: Use generated SDKs in Spring Boot applications
4. **Testing**: Verify event publishing and consumption

## Prerequisites

### Required Services
- **Event Registry Service** running on `http://localhost:8080`
- **PostgreSQL Database** running on `localhost:5432`
- **RabbitMQ** running on `localhost:5672` (for testing event flow)

### Required Tools
- **Postman** (or any REST client)
- **Java 21+**
- **Gradle 8.5+**

### Verify Services
```bash
# Check Event Registry Service
curl http://localhost:8080/actuator/health

# Check RabbitMQ (requires auth)
curl -u guest:guest http://localhost:15672/api/overview
```

---

## Part 1: Generate SDKs Using Postman

### Step 1: Import Postman Collection

Import the Event Registry Service collection:
- **File**: `Event-Registry-Service.postman_collection.json`
- **Location**: Project root directory

### Step 2: Complete Event Registration Workflow

Follow these requests in order:

#### 2.1 Create a Project
**Request**: `1. Projects > Create Project - E-Commerce`

**Body**:
```json
{
  "name": "ecommerce-platform",
  "groupId": "com.example.ecommerce",
  "description": "E-commerce platform event management"
}
```

**Response** (example):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "ecommerce-platform",
  "groupId": "com.example.ecommerce",
  "description": "E-commerce platform event management"
}
```

> ⚠️ **Important**: The `projectId` is automatically saved to Postman variables for subsequent requests.

#### 2.2 Register an Event
**Request**: `2. Events > Register Event - Order Created`

**Body**:
```json
{
  "name": "order.created",
  "exchange": "ecommerce.orders",
  "routingKey": "order.created",
  "fanoutEnabled": false
}
```

**Response**:
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "name": "order.created",
  "projectId": "550e8400-e29b-41d4-a716-446655440000",
  "exchange": "ecommerce.orders",
  "routingKey": "order.created"
}
```

> ⚠️ **Important**: The `eventId` is automatically saved to Postman variables.

#### 2.3 Add Event Schema Version
**Request**: `3. Event Versions > Add Event Version - Order Created v1.0.0`

**Body**: Complete JSON schema defining the event structure:
```json
{
  "version": "1.0.0",
  "schema": {
    "$schema": "http://json-schema.org/draft-07/schema#",
    "type": "object",
    "title": "OrderCreated",
    "properties": {
      "orderId": { "type": "string" },
      "customerId": { "type": "string" },
      "orderDate": { "type": "string", "format": "date-time" },
      "status": { "type": "string" },
      "totalAmount": { "type": "number" },
      "items": {
        "type": "array",
        "items": {
          "type": "object",
          "properties": {
            "productId": { "type": "string" },
            "quantity": { "type": "integer" },
            "price": { "type": "number" }
          }
        }
      }
    },
    "required": ["orderId", "customerId", "orderDate", "status", "totalAmount"]
  }
}
```

### Step 3: Generate Producer SDK

**Request**: `4. SDK Generation > Generate Producer SDK`

**Body**:
```json
{
  "sdkType": "PRODUCER",
  "version": "1.0.0",
  "eventNames": ["order.created"]
}
```

**Response**:
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "projectId": "550e8400-e29b-41d4-a716-446655440000",
  "sdkType": "PRODUCER",
  "version": "1.0.0",
  "mavenCoordinates": "com.eventregistry.sdk:ecommerce-platform-producer-sdk:1.0.0",
  "status": "SUCCESS",
  "sdkPath": "./generated-sdks/ecommerce-platform-producer-sdk-1.0.0",
  "generatedAt": "2025-11-20T10:30:00"
}
```

> ✅ **Success Indicators**:
> - `status`: "SUCCESS"
> - `mavenCoordinates`: Available for build.gradle
> - `sdkPath`: Location of generated SDK files

### Step 4: Generate Consumer SDK (Optional)

**Request**: `4. SDK Generation > Generate Consumer SDK`

**Body**:
```json
{
  "sdkType": "CONSUMER",
  "version": "1.0.0",
  "eventNames": ["order.created"]
}
```

**Response**: Similar structure with Consumer SDK coordinates.

---

## Part 2: Install SDK to Maven Local

After generating the SDK, you must publish it to your local Maven repository.

### Step 1: Navigate to SDK Directory

From the Event Registry Service project root:

```bash
cd generated-sdks/ecommerce-platform-producer-sdk-1.0.0
```

Or use the full path from `sdkPath` in the API response.

### Step 2: Verify SDK Structure

```bash
ls -la
```

Expected structure:
```
.
├── build.gradle
├── settings.gradle
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── eventregistry/
                    └── sdk/
                        └── ecommerceplatform/
                            ├── config/
                            │   └── PublisherConfig.java
                            ├── events/
                            │   └── OrderCreated.java
                            ├── publisher/
                            │   ├── EventPublisher.java
                            │   └── RabbitMQEventPublisher.java
                            └── serialization/
                                └── JsonSerializer.java
```

### Step 3: Publish to Maven Local

```bash
# If gradlew is not present, use your system gradle
./gradlew publishToMavenLocal

# Or
gradle publishToMavenLocal
```

**Expected Output**:
```
BUILD SUCCESSFUL in 5s
3 actionable tasks: 3 executed
```

### Step 4: Verify Installation

Check Maven Local repository:

```bash
ls -la ~/.m2/repository/com/eventregistry/sdk/ecommerce-platform-producer-sdk/1.0.0/
```

Expected files:
- `ecommerce-platform-producer-sdk-1.0.0.jar`
- `ecommerce-platform-producer-sdk-1.0.0.pom`

---

## Part 3: Integrate SDK into Client Application

### Step 1: Update build.gradle

Open `client-demo/build.gradle` and add the SDK dependency:

```groovy
dependencies {
    // ... existing dependencies ...
    
    // Producer SDK from Maven Local
    implementation 'com.eventregistry.sdk:ecommerce-platform-producer-sdk:1.0.0'
}
```

> 💡 **Tip**: Use the exact `mavenCoordinates` value from the SDK generation API response.

### Step 2: Refresh Gradle Dependencies

```bash
cd client-demo
./gradlew clean build --refresh-dependencies
```

### Step 3: Configure SDK Beans

Open `client-demo/src/main/java/com/example/clientdemo/config/SdkConfiguration.java`

#### 3.1 Add Imports

Replace the commented imports with actual SDK package names:

```java
import com.eventregistry.sdk.ecommerceplatform.config.PublisherConfig;
import com.eventregistry.sdk.ecommerceplatform.publisher.EventPublisher;
import com.eventregistry.sdk.ecommerceplatform.publisher.RabbitMQEventPublisher;
```

> 📝 **Note**: Package name is derived from project name: 
> - Project: `ecommerce-platform`
> - Package: `ecommerceplatform` (hyphens removed, camelCase)

#### 3.2 Uncomment Producer Bean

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

### Step 4: Verify application.yml Configuration

Check `client-demo/src/main/resources/application.yml`:

```yaml
sdk:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
    virtual-host: /
  producer:
    exchange: ecommerce.orders
    routing-key: order.created
```

> ⚠️ **Important**: Ensure `exchange` and `routing-key` match the event registration.

### Step 5: Use SDK in Service Layer

Example in `OrderService.java`:

```java
import com.eventregistry.sdk.ecommerceplatform.events.OrderCreated;
import com.eventregistry.sdk.ecommerceplatform.publisher.EventPublisher;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class OrderService {
    
    @Autowired
    private EventPublisher eventPublisher;
    
    public OrderResponse createOrder(OrderRequest request) {
        // Business logic...
        
        // Create event
        OrderCreated event = OrderCreated.builder()
                .orderId(orderId)
                .customerId(request.getCustomerId())
                .orderDate(LocalDateTime.now().toString())
                .status("PENDING")
                .totalAmount(totalAmount)
                .items(request.getItems())
                .shippingAddress(request.getShippingAddress())
                .build();
        
        // Publish event using SDK
        eventPublisher.publishOrderCreated(event);
        
        return response;
    }
}
```

### Step 6: Build and Run Client Application

```bash
cd client-demo
./gradlew clean build
./gradlew bootRun
```

Application should start on port 8081.

---

## Part 4: Test Client Application

### Step 1: Import Client Demo Postman Collection

Import the client collection:
- **File**: `client-demo/Client-Demo.postman_collection.json`
- **Location**: client-demo directory

### Step 2: Health Check

**Request**: `Health Check`

```
GET http://localhost:8081/api/orders/health
```

**Expected Response**:
```
Order service is running
```

### Step 3: Create Order (Basic)

**Request**: `Create Order - Basic`

**Body**:
```json
{
  "customerId": "CUST-12345",
  "items": [
    {
      "productId": "PROD-001",
      "quantity": 2,
      "price": 29.99
    },
    {
      "productId": "PROD-002",
      "quantity": 1,
      "price": 49.99
    }
  ],
  "shippingAddress": {
    "street": "123 Main St",
    "city": "Springfield",
    "state": "IL",
    "zipCode": "62701",
    "country": "USA"
  }
}
```

**Expected Response**:
```json
{
  "orderId": "ORD-1732096200123",
  "status": "PENDING",
  "totalAmount": 109.97,
  "message": "Order created and event published successfully"
}
```

### Step 4: Verify Event Publishing

Check application logs for:

```
INFO  o.s.a.r.c.CachingConnectionFactory : Created new connection: SimpleConnection@1a2b3c4d
INFO  c.e.clientdemo.service.OrderService : Publishing OrderCreated event for order: ORD-1732096200123
INFO  c.e.sdk.publisher.RabbitMQEventPublisher : Event published successfully to exchange: ecommerce.orders
```

### Step 5: Verify Event in RabbitMQ (Optional)

Access RabbitMQ Management UI:
- **URL**: http://localhost:15672
- **Credentials**: guest / guest

Navigate to:
1. **Exchanges** → Find `ecommerce.orders`
2. **Queues** → Check for bound queues
3. **Get Messages** → View published events

---

## Troubleshooting

### Issue: SDK Not Found During Build

**Error**:
```
Could not resolve: com.eventregistry.sdk:ecommerce-platform-producer-sdk:1.0.0
```

**Solutions**:
1. Verify SDK was published to Maven Local:
   ```bash
   ls ~/.m2/repository/com/eventregistry/sdk/ecommerce-platform-producer-sdk/1.0.0/
   ```

2. Check `mavenLocal()` is in repositories:
   ```groovy
   repositories {
       mavenCentral()
       mavenLocal()  // Required!
   }
   ```

3. Run with `--refresh-dependencies`:
   ```bash
   ./gradlew clean build --refresh-dependencies
   ```

### Issue: ClassNotFoundException for SDK Classes

**Error**:
```
java.lang.ClassNotFoundException: com.eventregistry.sdk.ecommerceplatform.config.PublisherConfig
```

**Solutions**:
1. Verify package name matches generated SDK (check `src/main/java` structure)
2. Confirm SDK is on classpath:
   ```bash
   ./gradlew dependencies | grep ecommerce-platform-producer-sdk
   ```

3. Check imports in `SdkConfiguration.java` match generated package names

### Issue: Bean Creation Failed

**Error**:
```
Error creating bean with name 'eventPublisher'
```

**Solutions**:
1. Ensure all `@Value` properties are defined in `application.yml`
2. Verify RabbitMQ connection settings are correct
3. Check RabbitMQ is running: `docker ps | grep rabbitmq`
4. Verify exchange exists in RabbitMQ Management UI

### Issue: Event Not Published

**Symptoms**: No errors, but events don't appear in RabbitMQ

**Solutions**:
1. Verify exchange name matches event registration:
   - Event registration: `"exchange": "ecommerce.orders"`
   - application.yml: `exchange: ecommerce.orders`

2. Check routing key matches:
   - Event registration: `"routingKey": "order.created"`
   - application.yml: `routing-key: order.created`

3. Enable debug logging in `application.yml`:
   ```yaml
   logging:
     level:
       com.eventregistry.sdk: DEBUG
       org.springframework.amqp: DEBUG
   ```

### Issue: Package Name Confusion

**Problem**: Don't know which package name to import

**Solution**: Check the generated SDK structure:

```bash
cd generated-sdks/ecommerce-platform-producer-sdk-1.0.0
find . -name "*.java" | head -5
```

Example output:
```
./src/main/java/com/eventregistry/sdk/ecommerceplatform/config/PublisherConfig.java
./src/main/java/com/eventregistry/sdk/ecommerceplatform/events/OrderCreated.java
./src/main/java/com/eventregistry/sdk/ecommerceplatform/publisher/EventPublisher.java
```

Package: `com.eventregistry.sdk.ecommerceplatform`

---

## Best Practices

### 1. Version Management
- Use semantic versioning for SDKs (1.0.0, 1.1.0, 2.0.0)
- Update SDK version when event schemas change
- Maintain backward compatibility when possible

### 2. Event Schema Design
- Define all required fields in JSON schema
- Use descriptive property names
- Include comprehensive descriptions
- Leverage format validators (date-time, email, uuid)

### 3. Error Handling
```java
try {
    eventPublisher.publishOrderCreated(event);
    log.info("Event published successfully");
} catch (Exception e) {
    log.error("Failed to publish event", e);
    // Implement retry logic or dead letter queue
}
```

### 4. Testing
- Test SDK generation with Postman collection
- Verify Maven Local installation before client integration
- Use RabbitMQ Management UI to monitor events
- Implement integration tests for event publishing

### 5. Documentation
- Keep README.md updated with current SDK versions
- Document event schemas in a central location
- Share Postman collections with team members

---

## Quick Reference

### API Endpoints

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/api/projects` | POST | Create project |
| `/api/projects/{id}/events` | POST | Register event |
| `/api/events/{id}/versions` | POST | Add event version |
| `/api/projects/{id}/generate-sdk` | POST | Generate SDK |
| `/api/projects/{id}/sdks` | GET | List project SDKs |
| `/api/sdks/{id}/info` | GET | Get SDK details |

### Gradle Commands

| Command | Purpose |
|---------|---------|
| `gradle publishToMavenLocal` | Install SDK to local Maven |
| `./gradlew clean build --refresh-dependencies` | Rebuild with fresh dependencies |
| `./gradlew dependencies` | List all dependencies |
| `./gradlew bootRun` | Run Spring Boot application |

### File Locations

| File | Purpose |
|------|---------|
| `Event-Registry-Service.postman_collection.json` | SDK generation API requests |
| `client-demo/Client-Demo.postman_collection.json` | Client application test requests |
| `client-demo/build.gradle` | SDK dependency configuration |
| `client-demo/src/main/java/com/example/clientdemo/config/SdkConfiguration.java` | SDK bean configuration |
| `generated-sdks/` | Generated SDK output directory |

---

## Additional Resources

- **Project Repository**: Check README.md for overall project documentation
- **API Documentation**: http://localhost:8080/swagger-ui.html (when service is running)
- **RabbitMQ Management**: http://localhost:15672
- **Sample Schemas**: `src/main/resources/examples/` directory

## Support

For issues or questions:
1. Check logs in `client-demo` application
2. Verify Event Registry Service logs
3. Review RabbitMQ Management UI
4. Consult troubleshooting section above

---

**Last Updated**: 2025-11-20

