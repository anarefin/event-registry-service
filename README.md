# Event Registry Service

A Spring Boot service that generates Producer and Consumer SDKs for RabbitMQ events based on JSON Schema definitions. Generated SDKs are automatically published to your local Maven repository for easy integration.

## Architecture

The Event Registry Service allows you to:
1. Register projects and events with JSON Schema definitions
2. Generate type-safe Producer/Consumer SDKs using FreeMarker templates
3. Automatically publish SDKs to local Maven repository (~/.m2)
4. Import generated SDKs in other projects with Maven/Gradle

## Technology Stack

- **JDK**: 21
- **Spring Boot**: 3.5.0
- **PostgreSQL**: 17
- **FreeMarker**: 2.3.33
- **RabbitMQ AMQP Client**: 5.22.0
- **JSON Schema Validator**: 1.5.3
- **Gradle**: 8.11

## Prerequisites

### Option 1: Docker (Recommended)
- Docker Engine 20.10+
- Docker Compose 2.0+

### Option 2: Local Development
- JDK 21
- PostgreSQL 17 running on localhost:5432
- Gradle (will be auto-downloaded by wrapper)
- RabbitMQ (for testing generated SDKs)

## Setup

### Option 1: Using Docker Compose (Recommended)

The easiest way to get started:

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

The application will be available at:
- Application: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

For detailed Docker instructions, see [DOCKER.md](DOCKER.md)

### Option 2: Local Development

#### 1. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE eventregistry;
```

Update `src/main/resources/application.yml` if needed:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/eventregistry
    username: postgres
    password: postgres
```

#### 2. Run the Application

```bash
./gradlew bootRun
```

The application will start on port 8080.

## API Documentation

Once running, access the Swagger UI at:
- http://localhost:8080/swagger-ui.html

## Usage Guide

### Step 1: Create a Project

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "payment-service",
    "groupId": "com.mycompany.events",
    "description": "Payment processing events"
  }'
```

Response:
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "name": "payment-service",
  "groupId": "com.mycompany.events",
  "description": "Payment processing events",
  "createdAt": "2024-11-19T10:00:00"
}
```

### Step 2: Register an Event

```bash
curl -X POST http://localhost:8080/api/projects/{projectId}/events \
  -H "Content-Type: application/json" \
  -d '{
    "name": "PaymentProcessed",
    "exchange": "events.exchange",
    "routingKey": "payment.processed",
    "fanoutEnabled": false
  }'
```

### Step 3: Add Event Schema Version

```bash
curl -X POST http://localhost:8080/api/events/{eventId}/versions \
  -H "Content-Type: application/json" \
  -d '{
    "version": "1.0.0",
    "schema": "{\"type\":\"object\",\"properties\":{\"orderId\":{\"type\":\"string\"},\"amount\":{\"type\":\"number\"},\"currency\":{\"type\":\"string\"}},\"required\":[\"orderId\",\"amount\"]}"
  }'
```

See `src/main/resources/examples/` for example schemas.

### Step 4: Generate Producer SDK

```bash
curl -X POST http://localhost:8080/api/projects/{projectId}/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "producer",
    "version": "1.0.0"
  }'
```

Response:
```json
{
  "id": "sdk-gen-id",
  "projectId": "project-id",
  "sdkType": "PRODUCER",
  "version": "1.0.0",
  "mavenCoordinates": "com.mycompany.events:payment-service-producer-sdk:1.0.0",
  "status": "SUCCESS",
  "sdkPath": "./generated-sdks/payment-service-producer-sdk-1.0.0",
  "generatedAt": "2024-11-19T10:05:00"
}
```

### Step 5: Generate Consumer SDK

```bash
curl -X POST http://localhost:8080/api/projects/{projectId}/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "consumer",
    "version": "1.0.0"
  }'
```

## Using Generated SDKs

### In Your Producer Application

Add dependency to `build.gradle`:

```groovy
dependencies {
    implementation 'com.mycompany.events:payment-service-producer-sdk:1.0.0'
}
```

Use the SDK:

```java
import com.mycompany.events.paymentservice.config.PublisherConfig;
import com.mycompany.events.paymentservice.publisher.EventPublisher;
import com.mycompany.events.paymentservice.publisher.RabbitMQEventPublisher;
import com.mycompany.events.paymentservice.model.PaymentProcessedEvent;

// Configure
PublisherConfig config = PublisherConfig.builder()
    .host("localhost")
    .port(5672)
    .username("guest")
    .password("guest")
    .exchange("events.exchange")
    .routingKey("payment.processed")
    .build();

// Publish
EventPublisher publisher = new RabbitMQEventPublisher(config);
PaymentProcessedEvent event = PaymentProcessedEvent.builder()
    .orderId("ORD-123")
    .amount(99.99)
    .currency("USD")
    .build();
    
publisher.publish(event);
publisher.close();
```

### In Your Consumer Application

Add dependency to `build.gradle`:

```groovy
dependencies {
    implementation 'com.mycompany.events:payment-service-consumer-sdk:1.0.0'
}
```

Use the SDK:

```java
import com.mycompany.events.paymentservice.config.ConsumerConfig;
import com.mycompany.events.paymentservice.consumer.EventConsumer;
import com.mycompany.events.paymentservice.consumer.RabbitMQEventConsumer;
import com.mycompany.events.paymentservice.model.PaymentProcessedEvent;

// Configure
ConsumerConfig config = ConsumerConfig.builder()
    .host("localhost")
    .port(5672)
    .username("guest")
    .password("guest")
    .exchange("events.exchange")
    .queueName("payment.queue")
    .routingKey("payment.processed")
    .build();

// Consume
EventConsumer consumer = new RabbitMQEventConsumer(config);
consumer.subscribe(PaymentProcessedEvent.class, event -> {
    System.out.println("Received payment: " + event.getOrderId());
    System.out.println("Amount: " + event.getAmount() + " " + event.getCurrency());
});

consumer.start();
```

## Project Structure

```
freemarker-demo/
├── src/main/
│   ├── java/com/eventregistry/
│   │   ├── EventRegistryApplication.java
│   │   ├── controller/          # REST API endpoints
│   │   ├── service/             # Business logic
│   │   ├── repository/          # Data access
│   │   ├── entity/              # JPA entities
│   │   ├── dto/                 # Request/Response DTOs
│   │   └── generator/           # SDK generation logic
│   └── resources/
│       ├── application.yml      # Configuration
│       ├── templates/           # FreeMarker templates
│       │   ├── producer/        # Producer SDK templates
│       │   └── consumer/        # Consumer SDK templates
│       └── examples/            # Example JSON schemas
├── generated-sdks/              # Generated SDK output (gitignored)
├── build.gradle
└── README.md
```

## API Endpoints

### Projects
- `POST /api/projects` - Create a project
- `GET /api/projects` - List all projects
- `GET /api/projects/{id}` - Get project details

### Events
- `POST /api/projects/{projectId}/events` - Register an event
- `GET /api/projects/{projectId}/events` - List project events
- `GET /api/events/{eventId}` - Get event details

### Event Versions
- `POST /api/events/{eventId}/versions` - Add event schema version
- `GET /api/events/{eventId}/versions` - List event versions
- `GET /api/events/{eventId}/versions/{version}` - Get specific version

### SDK Generation
- `POST /api/projects/{projectId}/generate-sdk` - Generate SDK
- `GET /api/projects/{projectId}/sdks` - List generated SDKs
- `GET /api/sdks/{id}/info` - Get SDK details

## Features

- **Type-safe SDKs**: Generated from JSON Schema definitions
- **Automatic Publishing**: SDKs published to local Maven repository
- **High-level APIs**: Connection pooling, error handling, serialization
- **Versioning**: Support for multiple schema versions
- **Documentation**: Auto-generated README for each SDK
- **Java 21**: Modern Java features and time types
- **Lombok Integration**: Reduced boilerplate in generated code

## Troubleshooting

### SDK Generation Fails

Check the logs for detailed error messages:
```bash
./gradlew bootRun
```

### Database Connection Issues

Ensure PostgreSQL is running:
```bash
psql -U postgres -d eventregistry
```

### Generated SDK Not Found in Maven Local

Check `~/.m2/repository/` for the generated SDK. The path will be:
```
~/.m2/repository/com/mycompany/events/payment-service-producer-sdk/1.0.0/
```

## Development

### Running Tests

```bash
./gradlew test
```

### Building

```bash
./gradlew build
```

## License

This is a POC (Proof of Concept) project.

