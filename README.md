# Event Registry Service

> **A Spring Boot service that automatically generates type-safe Producer and Consumer SDKs for RabbitMQ events from JSON Schema definitions.**

## 📋 Table of Contents

- [What is This?](#what-is-this)
- [Key Benefits](#key-benefits)
- [Quick Start](#quick-start)
- [How It Works](#how-it-works)
- [Detailed Setup](#detailed-setup)
- [Usage Guide](#usage-guide)
- [Using Generated SDKs](#using-generated-sdks)
- [API Reference](#api-reference)
- [Development](#development)
- [Troubleshooting](#troubleshooting)

## What is This?

Event Registry Service is a **code generation platform** that helps teams standardize event-driven communication. Instead of manually writing RabbitMQ producers and consumers for each service, you:

1. **Define your events** using JSON Schema (e.g., "UserRegistered", "OrderCreated")
2. **Generate SDKs** with one API call
3. **Import SDKs** into your microservices just like any other dependency
4. **Send and receive events** with type-safe, validated code

### Real-World Example

**Before Event Registry:**
```java
// Manual RabbitMQ code - error-prone, repetitive
ConnectionFactory factory = new ConnectionFactory();
factory.setHost("localhost");
Connection connection = factory.newConnection();
Channel channel = connection.createChannel();
channel.exchangeDeclare("events", "topic");
// ...50 more lines of boilerplate...
```

**After Event Registry:**
```java
// Generated SDK - clean, type-safe, validated
EventPublisher publisher = new RabbitMQEventPublisher(config);
publisher.publish(UserRegisteredEvent.builder()
    .userId("123")
    .email("user@example.com")
    .build());
```

## Key Benefits

✅ **Type Safety** - Compile-time validation of event payloads  
✅ **Auto-Validation** - JSON Schema validation built-in  
✅ **Zero Boilerplate** - No manual RabbitMQ connection code  
✅ **Versioning** - Support for multiple schema versions  
✅ **Consistency** - Same patterns across all microservices  
✅ **Faster Development** - Focus on business logic, not infrastructure  

## Quick Start

**Get up and running in 5 minutes:**

```bash
# 1. Start the service with Docker (includes PostgreSQL)
docker-compose up -d

# 2. Verify it's running
curl http://localhost:8080/actuator/health

# 3. Open Swagger UI in your browser
open http://localhost:8080/swagger-ui.html
```

**Now try the [Complete Walkthrough](#usage-guide) below to generate your first SDK!**

## How It Works

```
┌─────────────────────────────────────────────────────────────┐
│                    Event Registry Service                    │
│                                                               │
│  1. Register Event         2. Generate SDK                   │
│     + JSON Schema  ──────▶    + FreeMarker     ──────▶ SDK   │
│                                Templates                      │
│                                                               │
│  3. Publish to Maven       4. Import in Apps                 │
│     ~/.m2/repository ◀────    build.gradle                   │
└─────────────────────────────────────────────────────────────┘
                          ▼
            ┌──────────────────────────┐
            │   Your Microservices     │
            │  (Use Generated SDKs)    │
            └──────────────────────────┘
```

**Flow:**
1. **Define** - Create a project and register events with JSON schemas
2. **Generate** - Service generates Producer/Consumer SDKs using templates
3. **Publish** - SDKs auto-published to local Maven repository (~/.m2)
4. **Integrate** - Import SDKs in your apps via Gradle/Maven
5. **Use** - Call simple APIs to publish/consume events

## Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| **JDK** | 21 | Modern Java features (Records, Pattern Matching) |
| **Spring Boot** | 3.5.0 | REST API framework |
| **PostgreSQL** | 17 | Metadata storage (projects, events, schemas) |
| **FreeMarker** | 2.3.33 | Template engine for code generation |
| **RabbitMQ Client** | 5.22.0 | Generated SDK messaging |
| **JSON Schema Validator** | 1.5.3 | Schema validation |
| **Gradle** | 8.11 | Build tool |

## Detailed Setup

### Prerequisites

Choose your development approach:

<details>
<summary><b>🐳 Option 1: Docker (Recommended for Beginners)</b></summary>

**What you need:**
- [Docker Desktop](https://www.docker.com/products/docker-desktop) 20.10+ (includes Docker Compose)
- Any terminal (Terminal.app, iTerm, PowerShell, etc.)

**Advantages:**
- ✅ Everything pre-configured
- ✅ No manual database setup
- ✅ Works the same on Mac, Windows, Linux
- ✅ Clean uninstall (just remove containers)

</details>

<details>
<summary><b>💻 Option 2: Local Development (For Advanced Users)</b></summary>

**What you need:**
- [JDK 21](https://adoptium.net/) (or later)
- [PostgreSQL 17](https://www.postgresql.org/download/) running on port 5432
- Gradle (auto-downloaded by wrapper - no install needed!)
- [RabbitMQ](https://www.rabbitmq.com/download.html) (only for testing SDKs)

**Advantages:**
- ✅ Faster iteration during development
- ✅ Direct access to database
- ✅ Easier debugging

</details>

### 🚀 Installation

#### Option 1: Docker Setup (5 minutes)

```bash
# 1. Clone the repository
git clone <repository-url>
cd event-registry-service

# 2. Start everything (PostgreSQL + Application)
docker-compose up -d

# 3. Check if it's running
curl http://localhost:8080/actuator/health

# Expected output: {"status":"UP"}
```

**Useful Docker Commands:**
```bash
# View logs
docker-compose logs -f app

# Stop services
docker-compose down

# Restart after code changes
docker-compose restart app

# Complete cleanup (removes database data)
docker-compose down -v
```

#### Option 2: Local Development Setup (10 minutes)

**Step 1: Install PostgreSQL**

```bash
# macOS (using Homebrew)
brew install postgresql@17
brew services start postgresql@17

# Ubuntu/Debian
sudo apt install postgresql-17
sudo systemctl start postgresql

# Windows - Download installer from postgresql.org
```

**Step 2: Create Database**

```bash
# Connect to PostgreSQL
psql -U postgres

# In psql prompt:
CREATE DATABASE eventregistry;
\q
```

**Step 3: Configure Application**

Edit `src/main/resources/application.yml` if your PostgreSQL uses different credentials:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/eventregistry
    username: postgres        # Change if needed
    password: postgres        # Change if needed
```

**Step 4: Run Application**

```bash
# Make gradlew executable (Unix/Mac)
chmod +x gradlew

# Start the application
./gradlew bootRun

# Windows
gradlew.bat bootRun
```

**Verify it's running:**
```bash
curl http://localhost:8080/actuator/health
```

### 📚 Access Documentation

Once running, open these URLs:

| Resource | URL | Description |
|----------|-----|-------------|
| **Swagger UI** | http://localhost:8080/swagger-ui.html | Interactive API documentation |
| **API Docs JSON** | http://localhost:8080/v3/api-docs | OpenAPI specification |
| **Health Check** | http://localhost:8080/actuator/health | Service health status |

## Usage Guide

### Complete Walkthrough: Your First Event SDK

Let's create a payment event system from scratch. We'll:
- Create a project for payment events
- Define a "PaymentProcessed" event with schema
- Generate Producer and Consumer SDKs
- Use them in your applications

---

### Step 1: Create a Project

A **project** groups related events (e.g., all payment-related events).

**Using cURL:**
```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "payment-service",
    "groupId": "com.mycompany.events",
    "description": "Payment processing events"
  }'
```

**Or use Swagger UI:** http://localhost:8080/swagger-ui.html → `POST /api/projects`

**Response:**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "name": "payment-service",
  "groupId": "com.mycompany.events",
  "description": "Payment processing events",
  "createdAt": "2024-11-19T10:00:00"
}
```

**💡 Note:** Save the `id` - you'll need it in the next steps! Let's call it `PROJECT_ID`.

---

### Step 2: Register an Event

An **event** represents something that happened (e.g., "PaymentProcessed").

```bash
# Replace {PROJECT_ID} with the ID from Step 1
curl -X POST http://localhost:8080/api/projects/{PROJECT_ID}/events \
  -H "Content-Type: application/json" \
  -d '{
    "name": "PaymentProcessed",
    "exchange": "events.exchange",
    "routingKey": "payment.processed",
    "fanoutEnabled": false
  }'
```

**Response:**
```json
{
  "id": "event-123",
  "name": "PaymentProcessed",
  "exchange": "events.exchange",
  "routingKey": "payment.processed",
  "fanoutEnabled": false
}
```

**💡 Note:** Save the event `id` as `EVENT_ID`.

**What do these fields mean?**
- `exchange`: RabbitMQ exchange name (messages are published here)
- `routingKey`: Pattern for message routing (e.g., "payment.processed")
- `fanoutEnabled`: If true, broadcasts to all queues (ignores routing key)

---

### Step 3: Add Event Schema Version

Define what data your event contains using **JSON Schema**.

```bash
# Replace {EVENT_ID} with the ID from Step 2
curl -X POST http://localhost:8080/api/events/{EVENT_ID}/versions \
  -H "Content-Type: application/json" \
  -d '{
    "version": "1.0.0",
    "schema": "{\"type\":\"object\",\"properties\":{\"orderId\":{\"type\":\"string\"},\"amount\":{\"type\":\"number\"},\"currency\":{\"type\":\"string\"}},\"required\":[\"orderId\",\"amount\"]}"
  }'
```

**Schema explained (formatted for readability):**
```json
{
  "type": "object",
  "properties": {
    "orderId": { "type": "string" },
    "amount": { "type": "number" },
    "currency": { "type": "string" }
  },
  "required": ["orderId", "amount"]
}
```

This means:
- Every PaymentProcessed event MUST have `orderId` and `amount`
- `currency` is optional
- Types are validated automatically

**💡 Tip:** Check `src/main/resources/examples/` for more schema examples!

---

### Step 4: Generate Producer SDK

Now generate code for **publishing** events.

```bash
# Replace {PROJECT_ID} with the ID from Step 1
curl -X POST http://localhost:8080/api/projects/{PROJECT_ID}/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "producer",
    "version": "1.0.0"
  }'
```

**Response:**
```json
{
  "id": "sdk-gen-abc123",
  "projectId": "123e4567-e89b-12d3-a456-426614174000",
  "sdkType": "PRODUCER",
  "version": "1.0.0",
  "mavenCoordinates": "com.mycompany.events:payment-service-producer-sdk:1.0.0",
  "status": "SUCCESS",
  "sdkPath": "./generated-sdks/payment-service-producer-sdk-1.0.0",
  "generatedAt": "2024-11-19T10:05:00"
}
```

**What happened?**
- ✅ Code generated in `./generated-sdks/`
- ✅ Compiled to JAR file
- ✅ Published to Maven Local (`~/.m2/repository/`)
- ✅ Ready to use in your apps!

**💡 Important:** Copy the `mavenCoordinates` - you'll add this to your `build.gradle`.

---

### Step 5: Generate Consumer SDK

Generate code for **receiving** events.

```bash
# Replace {PROJECT_ID} with the ID from Step 1
curl -X POST http://localhost:8080/api/projects/{PROJECT_ID}/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "consumer",
    "version": "1.0.0"
  }'
```

**Response:**
```json
{
  "id": "sdk-gen-xyz789",
  "projectId": "123e4567-e89b-12d3-a456-426614174000",
  "sdkType": "CONSUMER",
  "version": "1.0.0",
  "mavenCoordinates": "com.mycompany.events:payment-service-consumer-sdk:1.0.0",
  "status": "SUCCESS",
  "sdkPath": "./generated-sdks/payment-service-consumer-sdk-1.0.0",
  "generatedAt": "2024-11-19T10:06:00"
}
```

**🎉 Success!** You now have Producer and Consumer SDKs ready to use!

## Using Generated SDKs

### Prerequisites for Using SDKs

Before using the generated SDKs, ensure you have:
1. **RabbitMQ running** (for message brokering)
   ```bash
   # Using Docker (easiest)
   docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
   
   # Access RabbitMQ Management UI at http://localhost:15672
   # Username: guest, Password: guest
   ```

2. **Maven Local configured** in your `build.gradle` or `pom.xml`

---

### 📤 Producer Application (Publishing Events)

**Step 1: Add SDK Dependency**

Add to your `build.gradle`:

```groovy
repositories {
    mavenLocal()  // Important: Include Maven Local
    mavenCentral()
}

dependencies {
    // Use the mavenCoordinates from SDK generation response
    implementation 'com.mycompany.events:payment-service-producer-sdk:1.0.0'
}
```

**For Maven users** (`pom.xml`):
```xml
<dependency>
    <groupId>com.mycompany.events</groupId>
    <artifactId>payment-service-producer-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

**Step 2: Publish Events**

```java
import com.mycompany.events.paymentservice.config.PublisherConfig;
import com.mycompany.events.paymentservice.publisher.EventPublisher;
import com.mycompany.events.paymentservice.publisher.RabbitMQEventPublisher;
import com.mycompany.events.paymentservice.model.PaymentProcessedEvent;

public class PaymentService {
    
    public void processPayment(String orderId, double amount) {
        // 1. Configure the publisher (do this once, reuse the instance)
        PublisherConfig config = PublisherConfig.builder()
            .host("localhost")           // RabbitMQ host
            .port(5672)                  // RabbitMQ port
            .username("guest")           // RabbitMQ username
            .password("guest")           // RabbitMQ password
            .exchange("events.exchange") // Must match event registration
            .routingKey("payment.processed")
            .build();

        // 2. Create publisher
        EventPublisher publisher = new RabbitMQEventPublisher(config);

        try {
            // 3. Build event (type-safe, auto-validated)
            PaymentProcessedEvent event = PaymentProcessedEvent.builder()
                .orderId(orderId)
                .amount(amount)
                .currency("USD")
                .build();
            
            // 4. Publish event
            publisher.publish(event);
            System.out.println("✅ Event published successfully!");
            
        } catch (Exception e) {
            System.err.println("❌ Failed to publish event: " + e.getMessage());
        } finally {
            // 5. Clean up
            publisher.close();
        }
    }
}
```

**Spring Boot Integration:**

```java
import org.springframework.stereotype.Service;
import javax.annotation.PreDestroy;

@Service
public class PaymentEventService {
    
    private final EventPublisher publisher;
    
    public PaymentEventService() {
        // Initialize in constructor (Spring will create as singleton)
        PublisherConfig config = PublisherConfig.builder()
            .host("localhost")
            .port(5672)
            .username("guest")
            .password("guest")
            .exchange("events.exchange")
            .routingKey("payment.processed")
            .build();
        
        this.publisher = new RabbitMQEventPublisher(config);
    }
    
    public void publishPaymentEvent(String orderId, double amount) {
        PaymentProcessedEvent event = PaymentProcessedEvent.builder()
            .orderId(orderId)
            .amount(amount)
            .currency("USD")
            .build();
        
        publisher.publish(event);
    }
    
    @PreDestroy
    public void cleanup() {
        publisher.close();
    }
}
```

---

### 📥 Consumer Application (Receiving Events)

**Step 1: Add SDK Dependency**

Add to your `build.gradle`:

```groovy
repositories {
    mavenLocal()  // Important: Include Maven Local
    mavenCentral()
}

dependencies {
    // Use the mavenCoordinates from SDK generation response
    implementation 'com.mycompany.events:payment-service-consumer-sdk:1.0.0'
}
```

**Step 2: Consume Events**

```java
import com.mycompany.events.paymentservice.config.ConsumerConfig;
import com.mycompany.events.paymentservice.consumer.EventConsumer;
import com.mycompany.events.paymentservice.consumer.RabbitMQEventConsumer;
import com.mycompany.events.paymentservice.model.PaymentProcessedEvent;

public class PaymentEventListener {
    
    public static void main(String[] args) {
        // 1. Configure the consumer
        ConsumerConfig config = ConsumerConfig.builder()
            .host("localhost")           // RabbitMQ host
            .port(5672)                  // RabbitMQ port
            .username("guest")           // RabbitMQ username
            .password("guest")           // RabbitMQ password
            .exchange("events.exchange") // Must match event registration
            .queueName("payment.queue")  // Your queue name
            .routingKey("payment.processed")
            .build();

        // 2. Create consumer
        EventConsumer consumer = new RabbitMQEventConsumer(config);

        // 3. Subscribe to events (with type-safe handler)
        consumer.subscribe(PaymentProcessedEvent.class, event -> {
            // This lambda is called for each received event
            System.out.println("📨 Received payment event!");
            System.out.println("   Order ID: " + event.getOrderId());
            System.out.println("   Amount: $" + event.getAmount());
            System.out.println("   Currency: " + event.getCurrency());
            
            // Process the payment here...
            processPayment(event);
        });

        // 4. Start consuming
        consumer.start();
        System.out.println("🎧 Listening for payment events...");
        
        // Keep the application running
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n🛑 Shutting down consumer...");
            consumer.close();
        }));
    }
    
    private static void processPayment(PaymentProcessedEvent event) {
        // Your business logic here
    }
}
```

**Spring Boot Integration:**

```java
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import javax.annotation.PreDestroy;

@Component
public class PaymentEventConsumer implements CommandLineRunner {
    
    private EventConsumer consumer;
    
    @Override
    public void run(String... args) {
        ConsumerConfig config = ConsumerConfig.builder()
            .host("localhost")
            .port(5672)
            .username("guest")
            .password("guest")
            .exchange("events.exchange")
            .queueName("payment.queue")
            .routingKey("payment.processed")
            .build();
        
        consumer = new RabbitMQEventConsumer(config);
        
        consumer.subscribe(PaymentProcessedEvent.class, this::handlePaymentEvent);
        consumer.start();
        
        System.out.println("✅ Payment event consumer started");
    }
    
    private void handlePaymentEvent(PaymentProcessedEvent event) {
        System.out.printf("Processing payment %s: $%.2f%n", 
            event.getOrderId(), event.getAmount());
        // Your business logic
    }
    
    @PreDestroy
    public void cleanup() {
        if (consumer != null) {
            consumer.close();
        }
    }
}
```

---

### 🧪 Testing Your Setup

**Terminal 1 - Start Consumer:**
```bash
cd your-consumer-app
./gradlew bootRun
# Should print: "🎧 Listening for payment events..."
```

**Terminal 2 - Publish Event:**
```bash
cd your-producer-app
./gradlew bootRun
# Or run your producer code
```

**Expected Output in Consumer:**
```
📨 Received payment event!
   Order ID: ORD-123
   Amount: $99.99
   Currency: USD
```

## Project Structure

Understanding the codebase:

```
event-registry-service/
├── src/main/
│   ├── java/com/eventregistry/
│   │   ├── EventRegistryApplication.java    # Main Spring Boot application
│   │   ├── controller/                      # REST API endpoints
│   │   │   ├── ProjectController.java       # Project CRUD operations
│   │   │   ├── EventController.java         # Event registration
│   │   │   ├── EventVersionController.java  # Schema version management
│   │   │   └── SDKController.java           # SDK generation endpoints
│   │   ├── service/                         # Business logic layer
│   │   │   ├── ProjectService.java
│   │   │   ├── EventService.java
│   │   │   └── SDKGenerationService.java    # Core SDK generation
│   │   ├── repository/                      # Data access (Spring Data JPA)
│   │   ├── entity/                          # Database entities
│   │   ├── dto/                             # API request/response objects
│   │   └── generator/                       # SDK generation engine
│   │       ├── CodeGenerator.java           # FreeMarker template processing
│   │       ├── ModelGenerator.java          # POJO generation from schema
│   │       └── MavenPublisher.java          # Publish to ~/.m2
│   └── resources/
│       ├── application.yml                  # App configuration
│       ├── templates/                       # FreeMarker templates
│       │   ├── producer/                    # Producer SDK templates
│       │   │   ├── Publisher.ftl
│       │   │   ├── PublisherConfig.ftl
│       │   │   └── build.gradle.ftl
│       │   └── consumer/                    # Consumer SDK templates
│       │       ├── Consumer.ftl
│       │       ├── ConsumerConfig.ftl
│       │       └── build.gradle.ftl
│       └── examples/                        # Sample JSON schemas
│           ├── user-registration-schema.json
│           ├── payment-event-schema.json
│           └── order-created-schema.json
├── generated-sdks/                          # Generated SDK output (gitignored)
│   └── payment-service-producer-sdk-1.0.0/
│       ├── src/main/java/...
│       ├── build.gradle
│       └── README.md
├── client-demo/                             # Example client application
├── docker-compose.yml                       # Docker setup
├── build.gradle                             # Main build file
└── README.md                                # You are here!
```

## API Reference

### 📁 Projects API

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/projects` | Create a new project | `{ "name": "...", "groupId": "...", "description": "..." }` |
| `GET` | `/api/projects` | List all projects | - |
| `GET` | `/api/projects/{id}` | Get project by ID | - |
| `PUT` | `/api/projects/{id}` | Update project | `{ "name": "...", "description": "..." }` |
| `DELETE` | `/api/projects/{id}` | Delete project | - |

### 🎯 Events API

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/projects/{projectId}/events` | Register event | `{ "name": "...", "exchange": "...", "routingKey": "..." }` |
| `GET` | `/api/projects/{projectId}/events` | List project events | - |
| `GET` | `/api/events/{eventId}` | Get event details | - |
| `PUT` | `/api/events/{eventId}` | Update event | `{ "name": "...", "routingKey": "..." }` |
| `DELETE` | `/api/events/{eventId}` | Delete event | - |

### 📋 Event Versions API

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/events/{eventId}/versions` | Add schema version | `{ "version": "1.0.0", "schema": "{...}" }` |
| `GET` | `/api/events/{eventId}/versions` | List all versions | - |
| `GET` | `/api/events/{eventId}/versions/{version}` | Get specific version | - |

### 🔧 SDK Generation API

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| `POST` | `/api/projects/{projectId}/generate-sdk` | Generate SDK | `{ "sdkType": "producer", "version": "1.0.0" }` |
| `GET` | `/api/projects/{projectId}/sdks` | List generated SDKs | - |
| `GET` | `/api/sdks/{id}/info` | Get SDK metadata | - |
| `GET` | `/api/sdks/{id}/download` | Download SDK ZIP | - |

**💡 Tip:** Use Swagger UI for interactive documentation: http://localhost:8080/swagger-ui.html

## Features

### Core Capabilities

✅ **Type-Safe Code Generation**
- Generates POJOs from JSON Schema
- Builder pattern for easy object construction
- Lombok annotations for cleaner code

✅ **Automatic Validation**
- JSON Schema validation on publish
- Compile-time type checking
- Runtime schema enforcement

✅ **Maven Integration**
- Auto-publish to Maven Local (~/.m2)
- Versioned artifacts
- Gradle/Maven compatible

✅ **Multi-Version Support**
- Multiple schema versions per event
- Backward compatibility
- Independent SDK versions

✅ **Production-Ready SDKs**
- Connection pooling
- Error handling & retries
- Graceful shutdown
- Configurable timeouts

✅ **Modern Java**
- Java 21 features
- Records & Pattern Matching
- Modern time APIs (java.time)

### Generated SDK Includes

Each generated SDK contains:
- 📦 **Model Classes** - Type-safe event POJOs
- 🔧 **Config Classes** - Builder-based configuration
- 📤 **Publisher/Consumer** - High-level messaging APIs
- 📚 **README** - Usage documentation
- 🏗️ **Build File** - Gradle build.gradle
- ✅ **Dependencies** - RabbitMQ, Jackson, validation

## Troubleshooting

### Common Issues & Solutions

<details>
<summary><b>❌ "Connection refused" when starting application</b></summary>

**Problem:** Cannot connect to PostgreSQL database.

**Solutions:**
1. **Check if PostgreSQL is running:**
   ```bash
   # macOS
   brew services list
   
   # Linux
   sudo systemctl status postgresql
   
   # Docker
   docker-compose ps
   ```

2. **Verify database exists:**
   ```bash
   psql -U postgres -l | grep eventregistry
   ```

3. **Check credentials in application.yml:**
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/eventregistry
       username: postgres
       password: postgres  # Make sure this matches your setup
   ```

</details>

<details>
<summary><b>❌ SDK generation returns "FAILED" status</b></summary>

**Problem:** SDK generation failed.

**Solutions:**
1. **Check application logs:**
   ```bash
   # Docker
   docker-compose logs -f app
   
   # Local
   ./gradlew bootRun  # Watch console output
   ```

2. **Common causes:**
   - Invalid JSON Schema (use https://www.jsonschemavalidator.net/)
   - Missing event or version
   - Filesystem permissions

3. **Verify event has a version:**
   ```bash
   curl http://localhost:8080/api/events/{EVENT_ID}/versions
   ```

</details>

<details>
<summary><b>❌ Generated SDK not found in Maven Local</b></summary>

**Problem:** Can't find SDK in `~/.m2/repository/`

**Solutions:**
1. **Check exact path:**
   ```bash
   # Path format: ~/.m2/repository/{groupId}/{artifactId}/{version}/
   ls -la ~/.m2/repository/com/mycompany/events/payment-service-producer-sdk/1.0.0/
   ```

2. **Verify SDK generation succeeded:**
   ```bash
   curl http://localhost:8080/api/projects/{PROJECT_ID}/sdks
   # Check status is "SUCCESS"
   ```

3. **Check file permissions:**
   ```bash
   ls -la ~/.m2/repository/
   # Should be writable by your user
   ```

4. **Force regeneration:**
   - Delete old SDK from `~/.m2`
   - Call generate-sdk API again

</details>

<details>
<summary><b>❌ "Dependency not found" when building consumer/producer app</b></summary>

**Problem:** Gradle/Maven can't find generated SDK.

**Solutions:**
1. **Add mavenLocal() repository:**
   ```groovy
   repositories {
       mavenLocal()  // Must be first!
       mavenCentral()
   }
   ```

2. **Check Maven coordinates match:**
   ```bash
   # Get correct coordinates from API
   curl http://localhost:8080/api/sdks/{SDK_ID}/info
   ```

3. **Clear Gradle cache and rebuild:**
   ```bash
   ./gradlew clean build --refresh-dependencies
   ```

</details>

<details>
<summary><b>❌ Events not being received by consumer</b></summary>

**Problem:** Consumer is running but not receiving messages.

**Solutions:**
1. **Check RabbitMQ is running:**
   ```bash
   docker ps | grep rabbitmq
   # OR
   curl http://localhost:15672  # Management UI
   ```

2. **Verify exchange and routing key match:**
   ```java
   // Producer
   .exchange("events.exchange")
   .routingKey("payment.processed")
   
   // Consumer (must match!)
   .exchange("events.exchange")
   .routingKey("payment.processed")
   ```

3. **Check RabbitMQ Management UI:**
   - Open http://localhost:15672
   - Login: guest/guest
   - Check Exchanges → "events.exchange" exists
   - Check Queues → your queue is bound to exchange

4. **Enable debug logging:**
   ```java
   // Add before creating consumer
   System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "debug");
   ```

</details>

<details>
<summary><b>❌ "Port 8080 already in use"</b></summary>

**Problem:** Another application is using port 8080.

**Solutions:**
1. **Find what's using the port:**
   ```bash
   # macOS/Linux
   lsof -i :8080
   
   # Windows
   netstat -ano | findstr :8080
   ```

2. **Change application port:**
   Edit `src/main/resources/application.yml`:
   ```yaml
   server:
     port: 8081  # Use different port
   ```

3. **Or stop the other application:**
   ```bash
   kill -9 <PID>
   ```

</details>

---

## Development

### 🛠️ Running Tests

```bash
# Run all tests
./gradlew test

# Run with coverage report
./gradlew test jacocoTestReport

# Run specific test class
./gradlew test --tests ProjectControllerTest
```

### 🏗️ Building

```bash
# Build without tests
./gradlew build -x test

# Build with tests
./gradlew build

# Clean and rebuild
./gradlew clean build
```

### 📦 Creating Docker Image

```bash
# Build Docker image
docker build -t event-registry-service:latest .

# Run your image
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/eventregistry \
  event-registry-service:latest
```

### 🔍 Debugging

**Enable Debug Logging:**

Edit `src/main/resources/application.yml`:
```yaml
logging:
  level:
    com.eventregistry: DEBUG
    org.hibernate.SQL: DEBUG
```

**Remote Debugging:**
```bash
./gradlew bootRun --debug-jvm

# Then attach debugger to port 5005
```

### 🧪 Manual Testing with Postman

Import the Postman collection:
- `Event-Registry-Service.postman_collection.json`
- `Advanced-Events-Demo.postman_collection.json`

Or use `curl` examples in this README.

---

## 📚 Additional Resources

### Related Documentation
- [Client Demo Guide](client-demo/README.md) - Example producer/consumer applications
- [Multi-Domain Setup](client-demo/README_MULTI_DOMAIN.md) - Multiple projects example
- [SDK Integration Guide](client-demo/SDK_INTEGRATION_GUIDE.md) - Detailed SDK usage
- [Local Setup Guide](LOCAL_SETUP_GUIDE.md) - Advanced local configuration
- [Testing Guide](TESTING_README.md) - Comprehensive testing instructions

### External Resources
- [JSON Schema Documentation](https://json-schema.org/)
- [RabbitMQ Tutorials](https://www.rabbitmq.com/getstarted.html)
- [FreeMarker Manual](https://freemarker.apache.org/docs/)
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)

---

## 🤝 Contributing

This is a POC (Proof of Concept) project. For improvements:

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

### Code Style
- Follow Java naming conventions
- Use Lombok for boilerplate reduction
- Add Javadoc for public APIs
- Write tests for new features

---

## 📝 License

This is a POC (Proof of Concept) project for demonstrating SDK generation patterns.

---

## 🎯 Next Steps

After completing this guide, you can:

1. **Explore Client Demo**
   ```bash
   cd client-demo
   cat README.md
   ```

2. **Try Multi-Domain Setup**
   - Multiple projects with different events
   - See `client-demo/README_MULTI_DOMAIN.md`

3. **Customize Templates**
   - Edit FreeMarker templates in `src/main/resources/templates/`
   - Regenerate SDKs to see changes

4. **Add Custom Validation**
   - Extend JSON Schema with custom validators
   - Add business logic in generated SDKs

5. **Production Deployment**
   - Set up proper database (not postgres/postgres!)
   - Configure RabbitMQ cluster
   - Add authentication/authorization
   - Set up artifact repository (Nexus/Artifactory)

---

## 💬 Need Help?

- Check the [Troubleshooting](#troubleshooting) section
- Review [Client Demo examples](client-demo/)
- Examine `src/main/resources/examples/` for schema samples
- Use Swagger UI for API exploration: http://localhost:8080/swagger-ui.html

**Happy Coding! 🚀**

