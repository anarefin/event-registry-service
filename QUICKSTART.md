# Quick Start Guide

Get started with the Event Registry Service in 5 minutes!

## Prerequisites

### Option 1: Docker (Easiest)
- Docker & Docker Compose

### Option 2: Local
- JDK 21
- PostgreSQL 17
- RabbitMQ (for testing generated SDKs)

## 1. Start the Application

### Using Docker (Recommended)

```bash
docker-compose up -d
```

### Using Local Setup

```bash
# Setup database
psql -U postgres -c "CREATE DATABASE eventregistry;"

# Run application
./gradlew bootRun
```

The application will start at http://localhost:8080

## 3. Access Swagger UI

Open your browser: http://localhost:8080/swagger-ui.html

## 4. Create Your First SDK

### Step 1: Create a Project

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "payment-service",
    "groupId": "com.mycompany.events",
    "description": "Payment events"
  }'
```

Save the `id` from the response (e.g., `PROJECT_ID`).

### Step 2: Register an Event

```bash
curl -X POST http://localhost:8080/api/projects/PROJECT_ID/events \
  -H "Content-Type: application/json" \
  -d '{
    "name": "PaymentProcessed",
    "exchange": "events.exchange",
    "routingKey": "payment.processed",
    "fanoutEnabled": false
  }'
```

Save the `id` from the response (e.g., `EVENT_ID`).

### Step 3: Add Event Schema

```bash
curl -X POST http://localhost:8080/api/events/EVENT_ID/versions \
  -H "Content-Type: application/json" \
  -d '{
    "version": "1.0.0",
    "schema": "{\"type\":\"object\",\"properties\":{\"orderId\":{\"type\":\"string\",\"description\":\"Order ID\"},\"amount\":{\"type\":\"number\",\"description\":\"Payment amount\"},\"currency\":{\"type\":\"string\",\"description\":\"Currency code\"}},\"required\":[\"orderId\",\"amount\",\"currency\"]}"
  }'
```

### Step 4: Generate Producer SDK

```bash
curl -X POST http://localhost:8080/api/projects/PROJECT_ID/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "producer",
    "version": "1.0.0"
  }'
```

The SDK will be:
- Generated in `./generated-sdks/`
- Published to `~/.m2/repository/com/mycompany/events/payment-service-producer-sdk/1.0.0/`

### Step 5: Use the SDK

Create a new project and add to `build.gradle`:

```groovy
dependencies {
    implementation 'com.mycompany.events:payment-service-producer-sdk:1.0.0'
}
```

Use it in your code:

```java
import com.mycompany.events.paymentservice.config.PublisherConfig;
import com.mycompany.events.paymentservice.publisher.EventPublisher;
import com.mycompany.events.paymentservice.publisher.RabbitMQEventPublisher;
import com.mycompany.events.paymentservice.model.PaymentProcessedEvent;

public class PaymentPublisher {
    public static void main(String[] args) throws Exception {
        PublisherConfig config = PublisherConfig.builder()
            .host("localhost")
            .port(5672)
            .username("guest")
            .password("guest")
            .exchange("events.exchange")
            .routingKey("payment.processed")
            .build();
        
        EventPublisher publisher = new RabbitMQEventPublisher(config);
        
        PaymentProcessedEvent event = PaymentProcessedEvent.builder()
            .orderId("ORD-12345")
            .amount(99.99)
            .currency("USD")
            .build();
        
        publisher.publish(event);
        System.out.println("Event published!");
        
        publisher.close();
    }
}
```

## Generate Consumer SDK

```bash
curl -X POST http://localhost:8080/api/projects/PROJECT_ID/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "consumer",
    "version": "1.0.0"
  }'
```

Use it:

```java
import com.mycompany.events.paymentservice.config.ConsumerConfig;
import com.mycompany.events.paymentservice.consumer.EventConsumer;
import com.mycompany.events.paymentservice.consumer.RabbitMQEventConsumer;
import com.mycompany.events.paymentservice.model.PaymentProcessedEvent;

public class PaymentConsumer {
    public static void main(String[] args) {
        ConsumerConfig config = ConsumerConfig.builder()
            .host("localhost")
            .port(5672)
            .username("guest")
            .password("guest")
            .exchange("events.exchange")
            .queueName("payment.queue")
            .routingKey("payment.processed")
            .build();
        
        EventConsumer consumer = new RabbitMQEventConsumer(config);
        
        consumer.subscribe(PaymentProcessedEvent.class, event -> {
            System.out.println("Received payment: " + event.getOrderId());
            System.out.println("Amount: " + event.getAmount() + " " + event.getCurrency());
        });
        
        consumer.start();
        System.out.println("Consumer started. Press CTRL+C to stop.");
    }
}
```

## Example Schemas

Check `src/main/resources/examples/` for more complex schema examples:
- `payment-event-schema.json` - Simple event
- `user-registration-schema.json` - Event with nested objects
- `order-created-schema.json` - Event with arrays and enums

## Troubleshooting

### Port 8080 already in use

Change the port in `application.yml`:
```yaml
server:
  port: 8081
```

### Database connection failed

Check PostgreSQL is running:
```bash
pg_isready
```

### SDK generation fails

Check logs for detailed error messages. Common issues:
- Invalid JSON schema
- Gradle not installed (needed for building generated SDKs)
- No events registered for the project

## Next Steps

- Explore the REST API with Swagger UI
- Add multiple events to a project
- Version your event schemas
- Test generated SDKs with RabbitMQ

For full documentation, see [README.md](README.md)

