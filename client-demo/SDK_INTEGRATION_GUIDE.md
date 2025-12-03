# SDK Integration Guide for Client Demo

## 🎯 Overview

This guide shows you how to integrate and use the **latest generated SDKs** in the client-demo application.

The client-demo demonstrates both **Producer** and **Consumer** SDK integration using Spring Boot auto-configuration.

---

## 🚀 Quick Start: Using Latest SDKs

### Step 1: Generate Fresh SDKs

#### Option A: Using Postman Collections

**Generate with Event Registry Service Collection:**

1. Import `Event-Registry-Service.postman_collection.json`
2. Run these requests in order:
   ```
   1. Create Project - E-Commerce ✓
   2. Register Event - Order Created ✓
   3. Add Event Version - Order Created v1.0.0 ✓
   4. Generate Producer SDK ✓
   5. Generate Consumer SDK ✓
   ```

**Or use Advanced Events Demo Collection:**

1. Import `Advanced-Events-Demo.postman_collection.json`
2. Run **"Setup - Create Projects"** → Create E-Commerce Project
3. Run **"Inventory Events"** or your chosen domain
4. Generate SDKs from **"SDK Generation"** folder

#### Option B: Using cURL Commands

```bash
# 1. Create Project
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "ecommerce-platform",
    "groupId": "com.example.ecommerce",
    "description": "E-commerce platform events"
  }'

# Save the returned project ID

# 2. Register Event
curl -X POST http://localhost:8080/api/projects/{projectId}/events \
  -H "Content-Type: application/json" \
  -d '{
    "name": "order.created",
    "exchange": "ecommerce.orders",
    "routingKey": "order.created",
    "fanoutEnabled": false
  }'

# Save the returned event ID

# 3. Add Event Schema
curl -X POST http://localhost:8080/api/events/{eventId}/versions \
  -H "Content-Type: application/json" \
  -d @../src/main/resources/examples/order-created-schema.json

# 4. Generate Producer SDK
curl -X POST http://localhost:8080/api/projects/{projectId}/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "PRODUCER",
    "version": "1.0.0",
    "eventNames": ["order.created"]
  }'

# 5. Generate Consumer SDK
curl -X POST http://localhost:8080/api/projects/{projectId}/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "CONSUMER",
    "version": "1.0.0",
    "eventNames": ["order.created"]
  }'
```

---

### Step 2: Publish SDKs to Maven Local

After SDKs are generated, publish them to your local Maven repository:

```bash
# Navigate to project root
cd freemarker-demo

# Publish Producer SDK
cd generated-sdks/ecommerce-platform/producer-sdk
gradle publishToMavenLocal
cd ../../..

# Publish Consumer SDK
cd generated-sdks/ecommerce-platform/consumer-sdk
gradle publishToMavenLocal
cd ../../..
```

**✅ Success Check:**
```bash
# Verify SDKs are in Maven Local
ls ~/.m2/repository/com/example/ecommerce/ecommerce-platform-producer-sdk/
ls ~/.m2/repository/com/example/ecommerce/ecommerce-platform-consumer-sdk/
```

---

### Step 3: Update Client Demo Dependencies

The `build.gradle` already includes the SDK dependencies:

```gradle
dependencies {
    // Producer SDK - for publishing events
    implementation 'com.example.ecommerce:ecommerce-platform-producer-sdk:1.0.0'
    
    // Consumer SDK - for consuming events
    implementation 'com.example.ecommerce:ecommerce-platform-consumer-sdk:1.0.0'
}
```

**If you generated SDKs with different coordinates**, update these lines with the Maven coordinates from the API response.

---

### Step 4: Rebuild Client Demo

```bash
cd client-demo
./gradlew clean build --refresh-dependencies
```

This will:
- Clean previous builds
- Download the latest SDKs from Maven Local
- Recompile with new dependencies

---

### Step 5: Start Client Demo

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8081`

**✅ Success Indicators:**
```
Started ClientDemoApplication in X seconds
RabbitMQ connection established
Consumer listening on queue: client-demo.queue
```

---

## 📦 What's Included in the SDKs

### Producer SDK Structure
```
producer-sdk/
├── src/main/java/
│   └── com/example/ecommerce/ecommerceplatform/
│       ├── model/
│       │   ├── OrderCreatedEvent.java     # Event model
│       │   ├── OrderItem.java             # Nested model
│       │   └── ShippingAddress.java       # Nested model
│       ├── publisher/
│       │   └── EventPublisher.java        # Publishing interface
│       ├── config/
│       │   ├── ProducerProperties.java    # Configuration
│       │   └── RabbitMQProducerAutoConfiguration.java
│       └── META-INF/
│           └── spring/
│               └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
├── build.gradle
└── README.md
```

### Consumer SDK Structure
```
consumer-sdk/
├── src/main/java/
│   └── com/example/ecommerce/ecommerceplatform/
│       ├── model/
│       │   └── OrderCreatedEvent.java     # Same event model
│       ├── consumer/
│       │   ├── MessageListener.java       # Listener interface
│       │   └── RabbitMQConsumer.java      # Consumer implementation
│       ├── config/
│       │   ├── ConsumerProperties.java    # Configuration
│       │   └── RabbitMQConsumerAutoConfiguration.java
│       └── META-INF/
│           └── spring/
│               └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
├── build.gradle
└── README.md
```

---

## 🔧 Configuration

### Minimal Configuration (Recommended)

The SDKs provide sensible defaults. In most cases, you don't need any configuration:

```yaml
# application.yml - MINIMAL (uses all defaults)
spring:
  application:
    name: client-demo

server:
  port: 8081
```

### Full Configuration (Override Defaults)

If you need to customize:

```yaml
# application.yml - FULL CONFIGURATION
spring:
  application:
    name: client-demo

server:
  port: 8081

# SDK Configuration (all optional)
sdk:
  rabbitmq:
    host: localhost          # Default: localhost
    port: 5672              # Default: 5672
    username: guest         # Default: guest
    password: guest         # Default: guest
    virtual-host: /         # Default: /
  
  producer:
    exchange: ecommerce.orders        # Has default from SDK generation
    routing-key: order.created        # Has default from SDK generation
  
  consumer:
    exchange: ecommerce.orders        # Has default from SDK generation
    queue-name: client-demo.queue     # Has default from SDK generation
    routing-key: order.created        # Has default from SDK generation

logging:
  level:
    com.example.clientdemo: INFO
    com.example.ecommerce: DEBUG      # See SDK operations
```

---

## 💻 Code Usage Examples

### Publishing Events (Producer SDK)

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    // Inject the EventPublisher from Producer SDK
    private final EventPublisher eventPublisher;
    
    public void createOrder(OrderRequest request) {
        // 1. Build the event using SDK model classes
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId("ORD-12345")
                .customerId("CUST-67890")
                .orderDate(OffsetDateTime.now())
                .status("PENDING")
                .totalAmount(199.99)
                .items(List.of(
                    OrderItem.builder()
                        .productId("PROD-001")
                        .quantity(2)
                        .price(99.99)
                        .build()
                ))
                .shippingAddress(ShippingAddress.builder()
                    .street("123 Main St")
                    .city("New York")
                    .state("NY")
                    .zipCode("10001")
                    .country("USA")
                    .build())
                .build();
        
        // 2. Publish the event - SDK handles everything!
        eventPublisher.publish(event);
        
        log.info("Event published successfully!");
    }
}
```

**What the SDK does for you:**
- ✅ Serializes the event to JSON
- ✅ Connects to RabbitMQ
- ✅ Publishes to the correct exchange and routing key
- ✅ Handles connection errors and retries
- ✅ Manages connection pooling

---

### Consuming Events (Consumer SDK)

```java
@Component
@Slf4j
public class OrderEventListener implements MessageListener<OrderCreatedEvent> {
    
    // This method is automatically called when an event is received
    @Override
    public void onMessage(OrderCreatedEvent event) {
        log.info("Received order: {}", event.getOrderId());
        log.info("Customer: {}", event.getCustomerId());
        log.info("Total: ${}", event.getTotalAmount());
        
        // Process the order
        processOrder(event);
    }
    
    private void processOrder(OrderCreatedEvent event) {
        // Your business logic here
    }
}
```

**What the SDK does for you:**
- ✅ Creates and binds the queue
- ✅ Sets up the RabbitMQ listener
- ✅ Deserializes JSON to event objects
- ✅ Calls your onMessage method
- ✅ Handles acknowledgments
- ✅ Manages error handling and retries

---

## 🧪 Testing the Integration

### Step 1: Start RabbitMQ

```bash
# Using Docker
docker run -d --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3-management

# Verify at http://localhost:15672 (guest/guest)
```

### Step 2: Start Client Demo

```bash
cd client-demo
./gradlew bootRun
```

### Step 3: Create an Order (Produces Event)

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

### Step 4: Check Logs

**Producer logs (event published):**
```
╔═══════════════════════════════════════════════════════════╗
║          CREATING ORDER                                   ║
╚═══════════════════════════════════════════════════════════╝
Customer ID: CUST-12345
Generated Order ID: ORD-A7B2C4D6
Total Amount: $109.97
─────────────────────────────────────────────────────────────
Publishing OrderCreatedEvent...
✓ OrderCreatedEvent published successfully
  - Exchange: ecommerce.orders (from SDK configuration)
  - Routing Key: order.created (from SDK configuration)
  - Order ID: ORD-A7B2C4D6
```

**Consumer logs (event received):**
```
╔═══════════════════════════════════════════════════════════╗
║          ORDER CREATED EVENT RECEIVED                     ║
╚═══════════════════════════════════════════════════════════╝
Order ID: ORD-A7B2C4D6
Customer ID: CUST-12345
Order Date: 2025-11-25T10:30:00Z
Status: PENDING
Total Amount: $109.97
Order Items (2 items):
  - Product: PROD-001, Quantity: 2, Price: $29.99
  - Product: PROD-002, Quantity: 1, Price: $49.99
Shipping Address: 123 Main St, Springfield, IL 62701, USA
─────────────────────────────────────────────────────────────
▸ Validating inventory for order: ORD-A7B2C4D6
▸ Reserving stock for order: ORD-A7B2C4D6
▸ Calculating shipping for order: ORD-A7B2C4D6
▸ Updating order status to CONFIRMED
▸ Sending confirmation email to customer
✓ Order processing workflow completed for: ORD-A7B2C4D6
```

### Step 5: Verify in RabbitMQ Management

1. Open http://localhost:15672
2. Login: guest/guest
3. Go to **Exchanges** → See `ecommerce.orders`
4. Go to **Queues** → See `client-demo.queue`
5. Check message rates and bindings

---

## 🔄 Updating to New SDK Versions

When event schemas change or you need to regenerate SDKs:

### 1. Generate New SDK Version

```bash
# Generate with new version number
curl -X POST http://localhost:8080/api/projects/{projectId}/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "PRODUCER",
    "version": "1.1.0",
    "eventNames": ["order.created"]
  }'
```

### 2. Publish to Maven Local

```bash
cd generated-sdks/ecommerce-platform/producer-sdk
gradle publishToMavenLocal
```

### 3. Update build.gradle

```gradle
dependencies {
    // Update version number
    implementation 'com.example.ecommerce:ecommerce-platform-producer-sdk:1.1.0'
    implementation 'com.example.ecommerce:ecommerce-platform-consumer-sdk:1.1.0'
}
```

### 4. Rebuild

```bash
cd client-demo
./gradlew clean build --refresh-dependencies
```

### 5. Update Code (if schema changed)

If the event schema changed, update your code to use new fields:

```java
// Old schema (v1.0.0)
event.getOldField();

// New schema (v1.1.0)
event.getNewField();
```

---

## 🐛 Troubleshooting

### Issue: SDK Not Found

**Error:**
```
Could not resolve: com.example.ecommerce:ecommerce-platform-producer-sdk:1.0.0
```

**Solution:**
1. Check SDK was generated:
   ```bash
   ls generated-sdks/ecommerce-platform/producer-sdk
   ```

2. Publish to Maven Local:
   ```bash
   cd generated-sdks/ecommerce-platform/producer-sdk
   gradle publishToMavenLocal
   ```

3. Verify in Maven Local:
   ```bash
   ls ~/.m2/repository/com/example/ecommerce/
   ```

4. Rebuild with refresh:
   ```bash
   cd client-demo
   ./gradlew clean build --refresh-dependencies
   ```

---

### Issue: RabbitMQ Connection Failed

**Error:**
```
Connection refused: localhost:5672
```

**Solution:**
1. Start RabbitMQ:
   ```bash
   docker start rabbitmq
   # or
   docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
   ```

2. Check RabbitMQ is running:
   ```bash
   docker ps | grep rabbitmq
   ```

3. Verify port is open:
   ```bash
   netstat -an | grep 5672
   ```

---

### Issue: Events Not Being Consumed

**Possible Causes:**

1. **Queue not bound to exchange**
   - Check RabbitMQ management UI
   - Verify binding exists between exchange and queue

2. **Wrong routing key**
   - Check `application.yml` consumer routing-key matches producer routing-key

3. **MessageListener not found**
   - Ensure your listener has `@Component` annotation
   - Verify it's in a package scanned by Spring Boot

**Debug:**
```yaml
logging:
  level:
    com.example.ecommerce: DEBUG
    org.springframework.amqp: DEBUG
```

---

### Issue: ClassNotFoundException

**Error:**
```
ClassNotFoundException: com.example.ecommerce.ecommerceplatform.model.OrderCreatedEvent
```

**Solution:**
1. Verify SDK is in classpath:
   ```bash
   ./gradlew dependencies | grep ecommerce-platform
   ```

2. Check SDK contains the class:
   ```bash
   cd generated-sdks/ecommerce-platform/producer-sdk
   ./gradlew assemble
   jar tf build/libs/*.jar | grep OrderCreatedEvent
   ```

3. Reimport and rebuild:
   ```bash
   ./gradlew clean build --refresh-dependencies
   ```

---

## 📚 Advanced Topics

### Using Multiple Events

If you need to consume multiple event types:

```java
@Component
@Slf4j
public class OrderEventListener implements MessageListener<OrderCreatedEvent> {
    @Override
    public void onMessage(OrderCreatedEvent event) {
        // Handle order created
    }
}

@Component
@Slf4j
public class PaymentEventListener implements MessageListener<PaymentProcessedEvent> {
    @Override
    public void onMessage(PaymentProcessedEvent event) {
        // Handle payment processed
    }
}
```

Generate SDK with multiple events:
```bash
curl -X POST http://localhost:8080/api/projects/{projectId}/generate-sdk \
  -d '{
    "sdkType": "CONSUMER",
    "version": "1.0.0",
    "eventNames": ["order.created", "payment.processed"]
  }'
```

---

### Custom Error Handling

Implement custom error handling in your listener:

```java
@Component
@Slf4j
public class OrderEventListener implements MessageListener<OrderCreatedEvent> {
    
    @Override
    public void onMessage(OrderCreatedEvent event) {
        try {
            processOrder(event);
        } catch (InvalidOrderException e) {
            log.warn("Invalid order received: {}", event.getOrderId());
            // Don't rethrow - message will be acknowledged and removed
        } catch (Exception e) {
            log.error("Failed to process order: {}", event.getOrderId(), e);
            // Rethrow - message will be requeued or sent to DLQ
            throw new RuntimeException("Processing failed", e);
        }
    }
}
```

---

### Transactional Publishing

For guaranteed message delivery:

```java
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    
    public void createOrder(OrderRequest request) {
        // 1. Save to database
        Order order = orderRepository.save(buildOrder(request));
        
        // 2. Publish event - if this fails, transaction rolls back
        OrderCreatedEvent event = buildEvent(order);
        eventPublisher.publish(event);
        
        // Both DB save and event publish succeed, or both fail
    }
}
```

---

## 🎓 Best Practices

1. **Version your SDKs**: Use semantic versioning (1.0.0, 1.1.0, 2.0.0)

2. **Generate fresh SDKs**: Regenerate after schema changes

3. **Test locally**: Always test in local environment first

4. **Monitor logs**: Enable DEBUG logging during development

5. **Handle failures**: Implement proper error handling and retries

6. **Use Maven Local for development**: Only use Maven Central for production

7. **Keep SDKs in sync**: Producer and consumer should use matching schemas

8. **Document changes**: Keep track of schema versions and breaking changes

---

## 📞 Need Help?

- **SDK Generation Issues**: Check Event Registry Service logs
- **RabbitMQ Issues**: Check RabbitMQ management UI at http://localhost:15672
- **Build Issues**: Run `./gradlew clean build --refresh-dependencies`
- **Runtime Issues**: Enable DEBUG logging for SDK packages

---

## 🎉 You're Ready!

You now have:
- ✅ Latest SDKs integrated
- ✅ Producer publishing events
- ✅ Consumer listening for events
- ✅ Auto-configuration working
- ✅ Complete understanding of the flow

**Happy Event Streaming! 🚀**

