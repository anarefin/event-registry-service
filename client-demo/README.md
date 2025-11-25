# Spring Boot Client Demo

A Spring Boot application demonstrating integration with generated Producer and Consumer SDKs from the Event Registry Service.

## Overview

This client application showcases:
- **Producer SDK Integration**: Publishing events via REST API endpoints
- **Consumer SDK Integration**: Consuming and processing events asynchronously
- **Complete Event Flow**: End-to-end demonstration from event creation to consumption
- **Business Logic**: Sample order processing workflow

## Architecture

```
┌─────────────┐         ┌──────────────┐         ┌─────────────┐
│   REST API  │────────▶│ OrderService │────────▶│  Producer   │
│ (Controller)│         │              │         │     SDK     │
└─────────────┘         └──────────────┘         └──────┬──────┘
                                                         │
                                                         ▼
                                                  ┌─────────────┐
                                                  │  RabbitMQ   │
                                                  │  Exchange   │
                                                  └──────┬──────┘
                                                         │
                                                         ▼
                                                  ┌─────────────┐
                                                  │  Consumer   │
                                                  │     SDK     │
                                                  └──────┬──────┘
                                                         │
                                                         ▼
                                                  ┌─────────────┐
                                                  │Event Listener│
                                                  │  (Business) │
                                                  └─────────────┘
```

## Prerequisites

1. **Java 21** or higher
2. **Gradle 8.x** or higher
3. **RabbitMQ** running on `localhost:5672` (or configure in `application.yml`)
4. **Event Registry Service** running to generate SDKs
5. **Generated SDKs** published to Maven Local repository

## Setup Instructions

### Step 1: Start RabbitMQ

Using Docker:
```bash
docker run -d --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3-management
```

Or use the docker-compose from the main project.

### Step 2: Start Event Registry Service

```bash
cd ..
./gradlew bootRun
```

The service should be available at `http://localhost:8080`

### Step 3: Generate SDKs

#### 3.1 Create a Project

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "demo-project",
    "groupId": "com.eventregistry.sdk",
    "description": "Demo project for SDK generation"
  }'
```

Save the returned project ID.

#### 3.2 Create an Event

```bash
curl -X POST http://localhost:8080/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "projectId": "YOUR_PROJECT_ID",
    "name": "order.created",
    "description": "Event when an order is created",
    "exchange": "events.exchange",
    "routingKey": "order.created"
  }'
```

Save the returned event ID.

#### 3.3 Create Event Version with Schema

```bash
curl -X POST http://localhost:8080/api/event-versions \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "YOUR_EVENT_ID",
    "version": "1.0.0",
    "schema": {
      "$schema": "http://json-schema.org/draft-07/schema#",
      "type": "object",
      "title": "OrderCreated",
      "description": "Event emitted when a new order is created",
      "properties": {
        "orderId": {
          "type": "string",
          "description": "Unique order identifier"
        },
        "customerId": {
          "type": "string",
          "description": "Customer identifier"
        },
        "orderDate": {
          "type": "string",
          "format": "date-time",
          "description": "Order creation timestamp"
        },
        "status": {
          "type": "string",
          "description": "Order status",
          "enum": ["PENDING", "CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"]
        },
        "totalAmount": {
          "type": "number",
          "description": "Total order amount"
        },
        "items": {
          "type": "array",
          "description": "Order items",
          "items": {
            "type": "object",
            "properties": {
              "productId": {"type": "string"},
              "quantity": {"type": "integer"},
              "price": {"type": "number"}
            }
          }
        },
        "shippingAddress": {
          "type": "object",
          "properties": {
            "street": {"type": "string"},
            "city": {"type": "string"},
            "state": {"type": "string"},
            "zipCode": {"type": "string"},
            "country": {"type": "string"}
          }
        }
      },
      "required": ["orderId", "customerId", "orderDate", "status", "totalAmount"]
    },
    "status": "ACTIVE"
  }'
```

#### 3.4 Generate Producer SDK

```bash
curl -X POST http://localhost:8080/api/sdk/generate \
  -H "Content-Type: application/json" \
  -d '{
    "projectId": "YOUR_PROJECT_ID",
    "sdkType": "PRODUCER",
    "version": "1.0.0"
  }'
```

This will:
- Generate the producer SDK code
- Build it with Gradle
- Publish to Maven Local repository

#### 3.5 Generate Consumer SDK

```bash
curl -X POST http://localhost:8080/api/sdk/generate \
  -H "Content-Type: application/json" \
  -d '{
    "projectId": "YOUR_PROJECT_ID",
    "sdkType": "CONSUMER",
    "version": "1.0.0"
  }'
```

### Step 4: Update Client Demo Dependencies

Edit `build.gradle` and add the generated SDK dependencies:

```gradle
dependencies {
    // ... other dependencies ...
    
    // Generated SDKs (update with actual coordinates)
    implementation 'com.eventregistry.sdk:demo-project-producer-sdk:1.0.0'
    implementation 'com.eventregistry.sdk:demo-project-consumer-sdk:1.0.0'
}
```

### Step 5: Configure SDK Integration

#### 5.1 Update SdkConfiguration.java

Uncomment and update the bean definitions in `config/SdkConfiguration.java` with the actual SDK package names:

```java
import com.eventregistry.sdk.demoproject.config.PublisherConfig;
import com.eventregistry.sdk.demoproject.config.ConsumerConfig;
import com.eventregistry.sdk.demoproject.publisher.EventPublisher;
import com.eventregistry.sdk.demoproject.publisher.RabbitMQEventPublisher;

// ... in SdkConfiguration class:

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

@Bean
public ConsumerConfig consumerConfig() {
    return ConsumerConfig.builder()
            .host(host)
            .port(port)
            .username(username)
            .password(password)
            .virtualHost(virtualHost)
            .exchange(consumerExchange)
            .queueName(queueName)
            .routingKey(consumerRoutingKey)
            .build();
}
```

#### 5.2 Update OrderService.java

Uncomment the event publishing code in `service/OrderService.java` and adjust the imports:

```java
import com.eventregistry.sdk.demoproject.model.OrderCreatedEvent;
import com.eventregistry.sdk.demoproject.publisher.EventPublisher;

// Add field:
private final EventPublisher eventPublisher;

// Uncomment the event publishing logic in createOrder() method
```

#### 5.3 Update OrderEventListener.java

Uncomment and implement the `MessageListener` interface in `listener/OrderEventListener.java`:

```java
import com.eventregistry.sdk.demoproject.model.OrderCreatedEvent;
import com.eventregistry.sdk.demoproject.consumer.MessageListener;

@Component
@Slf4j
public class OrderEventListener implements MessageListener<OrderCreatedEvent> {
    
    @Override
    public void onMessage(OrderCreatedEvent event) {
        // Uncomment the implementation
    }
}
```

#### 5.4 Update ConsumerService.java

Uncomment the consumer lifecycle methods in `service/ConsumerService.java`:

```java
import com.eventregistry.sdk.demoproject.config.ConsumerConfig;
import com.eventregistry.sdk.demoproject.consumer.EventConsumer;
import com.eventregistry.sdk.demoproject.consumer.RabbitMQEventConsumer;
import com.eventregistry.sdk.demoproject.model.OrderCreatedEvent;

// Uncomment the fields and lifecycle methods
```

### Step 6: Build and Run

```bash
./gradlew build
./gradlew bootRun
```

The application will start on port `8081`.

## Usage Examples

### Create an Order (Publish Event)

```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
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
  }'
```

Expected Response:
```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "customerId": "CUST-12345",
  "status": "PENDING",
  "totalAmount": 109.97,
  "orderDate": "2024-11-20T10:30:00",
  "message": "Order created successfully"
}
```

### Check Application Logs

The consumer will automatically receive and process the event:

```
INFO  [nio-8081-exec-1] c.e.c.controller.OrderController : Received order creation request for customer: CUST-12345
INFO  [nio-8081-exec-1] c.e.c.service.OrderService : Creating order for customer: CUST-12345
INFO  [nio-8081-exec-1] c.e.c.service.OrderService : OrderCreatedEvent published for order: 550e8400-...
INFO  [nio-8081-exec-1] c.e.c.controller.OrderController : Order created successfully: 550e8400-...
INFO  [ntContainer#0-1] c.e.c.listener.OrderEventListener : === Received OrderCreatedEvent ===
INFO  [ntContainer#0-1] c.e.c.listener.OrderEventListener : Order ID: 550e8400-...
INFO  [ntContainer#0-1] c.e.c.listener.OrderEventListener : Customer ID: CUST-12345
INFO  [ntContainer#0-1] c.e.c.listener.OrderEventListener : Status: PENDING
INFO  [ntContainer#0-1] c.e.c.listener.OrderEventListener : Total Amount: $109.97
```

### Health Check

```bash
curl http://localhost:8081/api/orders/health
```

Response:
```
Order service is running
```

## Configuration

Edit `src/main/resources/application.yml` to customize:

```yaml
spring:
  rabbitmq:
    host: localhost       # RabbitMQ host
    port: 5672           # RabbitMQ port
    username: guest      # Username
    password: guest      # Password

server:
  port: 8081            # Application port

sdk:
  producer:
    exchange: events.exchange       # Producer exchange
    routing-key: order.created      # Producer routing key
  consumer:
    exchange: events.exchange       # Consumer exchange
    queue-name: client-demo.queue   # Consumer queue
    routing-key: order.created      # Consumer routing key
```

## Project Structure

```
client-demo/
├── build.gradle                          # Build configuration
├── settings.gradle                       # Project settings
├── README.md                            # This file
└── src/
    └── main/
        ├── java/
        │   └── com/example/clientdemo/
        │       ├── ClientDemoApplication.java       # Main application
        │       ├── config/
        │       │   └── SdkConfiguration.java       # SDK bean configuration
        │       ├── controller/
        │       │   └── OrderController.java        # REST endpoints
        │       ├── dto/
        │       │   ├── OrderRequest.java           # Request DTO
        │       │   └── OrderResponse.java          # Response DTO
        │       ├── listener/
        │       │   └── OrderEventListener.java     # Event consumer
        │       └── service/
        │           ├── OrderService.java           # Producer service
        │           └── ConsumerService.java        # Consumer lifecycle
        └── resources/
            └── application.yml                     # Configuration
```

## Troubleshooting

### Build Fails - SDK Dependencies Not Found

**Problem**: Gradle cannot find the SDK dependencies.

**Solution**: 
1. Ensure SDKs are generated and published to Maven Local
2. Check `~/.m2/repository/com/eventregistry/sdk/` for the SDK artifacts
3. Verify the dependency coordinates match the generated SDKs

### Consumer Not Starting

**Problem**: Consumer fails to start or doesn't receive messages.

**Solution**:
1. Check RabbitMQ is running: `docker ps | grep rabbitmq`
2. Verify exchange and queue configuration in `application.yml`
3. Ensure routing keys match between producer and consumer
4. Check RabbitMQ management UI: `http://localhost:15672` (guest/guest)

### Events Not Being Published

**Problem**: REST API works but events aren't published.

**Solution**:
1. Check producer SDK is properly configured in `SdkConfiguration.java`
2. Verify event publishing code is uncommented in `OrderService.java`
3. Check application logs for publishing errors
4. Ensure RabbitMQ exchange exists and is properly configured

### Connection Refused

**Problem**: Application fails to connect to RabbitMQ.

**Solution**:
1. Verify RabbitMQ is running: `docker ps`
2. Check connection details in `application.yml`
3. Test connection: `telnet localhost 5672`
4. Check firewall settings

## Development Tips

### Hot Reload

Use Spring Boot DevTools for automatic restarts during development:

```gradle
dependencies {
    developmentOnly 'org.springframework.boot:spring-boot-devtools'
}
```

### Testing the Flow

1. Start RabbitMQ
2. Start the client application
3. Send a POST request to create an order
4. Watch the logs to see the complete flow:
   - REST request received
   - Order created
   - Event published
   - Event received by consumer
   - Event processed

### Monitoring

- **Application Logs**: Check console output for event flow
- **RabbitMQ UI**: `http://localhost:15672` - Monitor queues and messages
- **Health Endpoint**: `GET /api/orders/health` - Check application status

## Next Steps

1. **Add More Events**: Generate SDKs for other event types (e.g., `order.updated`, `payment.processed`)
2. **Error Handling**: Implement retry logic and dead letter queues
3. **Monitoring**: Add metrics and tracing (e.g., Micrometer, Zipkin)
4. **Testing**: Add integration tests for the complete flow
5. **Documentation**: Generate API docs with SpringDoc/Swagger

## Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring AMQP Documentation](https://spring.io/projects/spring-amqp)
- [RabbitMQ Tutorials](https://www.rabbitmq.com/getstarted.html)
- [Event Registry Service](../README.md)

## License

This is a demo application for educational purposes.

