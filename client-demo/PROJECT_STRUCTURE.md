# Client Demo Project Structure

## Complete File Tree

```
client-demo/
├── build.gradle                   # Gradle build configuration with Spring Boot & SDKs
├── settings.gradle                # Project name configuration
├── gradlew                        # Gradle wrapper script (executable)
├── .gitignore                     # Git ignore patterns
│
├── README.md                      # Comprehensive documentation (architecture, setup, usage)
├── QUICKSTART.md                  # Fast 5-step setup guide
├── PROJECT_STRUCTURE.md           # This file - project structure overview
├── sample-requests.http           # HTTP request examples for testing
├── verify-setup.sh                # Setup verification script (executable)
│
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── example/
        │           └── clientdemo/
        │               │
        │               ├── ClientDemoApplication.java       # Spring Boot main class
        │               │
        │               ├── config/
        │               │   └── SdkConfiguration.java       # SDK bean configuration
        │               │
        │               ├── controller/
        │               │   └── OrderController.java        # REST API endpoints
        │               │
        │               ├── dto/
        │               │   ├── OrderRequest.java           # Order creation request DTO
        │               │   └── OrderResponse.java          # Order creation response DTO
        │               │
        │               ├── listener/
        │               │   └── OrderEventListener.java     # Event consumer/handler
        │               │
        │               └── service/
        │                   ├── OrderService.java           # Business logic & event publishing
        │                   └── ConsumerService.java        # Consumer lifecycle management
        │
        └── resources/
            └── application.yml                             # Application configuration

Total: 16 files
```

## File Purposes

### Build & Configuration

| File | Purpose |
|------|---------|
| `build.gradle` | Gradle build with Spring Boot 3.2.0, SDK dependencies, Lombok |
| `settings.gradle` | Project name: client-demo |
| `gradlew` | Gradle wrapper for consistent builds |
| `.gitignore` | Standard Spring Boot ignore patterns |

### Documentation

| File | Purpose | Lines |
|------|---------|-------|
| `README.md` | Complete guide: architecture, setup, usage, troubleshooting | ~450 |
| `QUICKSTART.md` | Fast setup in 5 steps | ~120 |
| `PROJECT_STRUCTURE.md` | This file - structure overview | ~200 |
| `sample-requests.http` | HTTP request examples for testing | ~90 |

### Scripts

| File | Purpose |
|------|---------|
| `verify-setup.sh` | Checks prerequisites, RabbitMQ, SDKs, configuration |

### Application Code

#### Core Application
- `ClientDemoApplication.java` - Spring Boot main class with @SpringBootApplication

#### Configuration Layer
- `config/SdkConfiguration.java` - Bean configuration for Producer and Consumer SDKs

#### Presentation Layer (REST API)
- `controller/OrderController.java` - REST endpoints: POST /api/orders, GET /api/orders/health
- `dto/OrderRequest.java` - Request DTO with customer, items, shipping address
- `dto/OrderResponse.java` - Response DTO with order ID, status, total, timestamp

#### Service Layer (Business Logic)
- `service/OrderService.java` - Order creation, calculation, event publishing
- `service/ConsumerService.java` - Consumer initialization and lifecycle

#### Consumer Layer (Event Processing)
- `listener/OrderEventListener.java` - MessageListener implementation for event handling

#### Configuration
- `resources/application.yml` - RabbitMQ connection, exchange, queue, routing keys

## Code Statistics

```
File Type          Files    Lines    Purpose
─────────────────────────────────────────────────────────
Java                  8      ~850    Application code
YAML                  1       30     Configuration
Gradle                2       50     Build configuration
Markdown              3      ~770    Documentation
HTTP                  1       90     API examples
Shell                 1      ~180    Verification script
─────────────────────────────────────────────────────────
Total                16     ~1970    Complete project
```

## Package Structure

```
com.example.clientdemo
├── ClientDemoApplication          # Main class
├── config
│   └── SdkConfiguration          # @Configuration - SDK beans
├── controller
│   └── OrderController           # @RestController - REST API
├── dto
│   ├── OrderRequest              # Request DTO
│   └── OrderResponse             # Response DTO
├── listener
│   └── OrderEventListener        # @Component - Event handler
└── service
    ├── OrderService              # @Service - Business logic
    └── ConsumerService           # @Service - Consumer lifecycle
```

## Dependency Tree

```
Spring Boot Application
├── Spring Web (REST API)
├── Spring AMQP (RabbitMQ)
├── Producer SDK (Maven Local)
│   ├── EventPublisher interface
│   ├── PublisherConfig
│   └── OrderCreatedEvent model
├── Consumer SDK (Maven Local)
│   ├── EventConsumer interface
│   ├── ConsumerConfig
│   ├── MessageListener<T>
│   └── OrderCreatedEvent model
└── Utilities
    ├── Lombok (boilerplate reduction)
    └── Jackson (JSON serialization)
```

## Configuration Files

### application.yml Structure

```yaml
spring:
  application:
    name: client-demo
  rabbitmq:           # RabbitMQ connection
    host, port, username, password, virtual-host

server:
  port: 8081          # Application port

sdk:
  rabbitmq:           # SDK RabbitMQ config
    host, port, username, password, virtual-host
  producer:           # Producer SDK config
    exchange, routing-key
  consumer:           # Consumer SDK config
    exchange, queue-name, routing-key

logging:
  level:              # Logging configuration
```

## Entry Points

### 1. Application Start
```
main() → ClientDemoApplication → Spring Boot initialization
```

### 2. REST API Request
```
HTTP Request → OrderController → OrderService → Producer SDK → RabbitMQ
```

### 3. Event Consumption
```
RabbitMQ → Consumer SDK → OrderEventListener.onMessage() → Business Logic
```

## Template Code Locations

Files with commented SDK code (requires activation):

1. **SdkConfiguration.java**
   - Lines: Producer SDK bean configuration
   - Lines: Consumer SDK bean configuration

2. **OrderService.java**
   - Lines: Event creation and publishing logic

3. **OrderEventListener.java**
   - Lines: MessageListener interface implementation
   - Lines: Event processing logic

4. **ConsumerService.java**
   - Lines: Consumer initialization (@PostConstruct)
   - Lines: Consumer shutdown (@PreDestroy)

## External Dependencies

### Required Services
- **RabbitMQ** (localhost:5672) - Message broker
- **Event Registry Service** (localhost:8080) - SDK generation

### Required Libraries (Maven Local)
- Producer SDK JAR
- Consumer SDK JAR

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | /api/orders | Create order and publish event |
| GET | /api/orders/health | Health check endpoint |

## Events

| Event | Direction | Schema |
|-------|-----------|--------|
| OrderCreatedEvent | Produces & Consumes | orderId, customerId, orderDate, status, totalAmount, items[], shippingAddress{} |

## Next Steps After Setup

1. ✅ Run `./verify-setup.sh` to check prerequisites
2. ✅ Generate SDKs via Event Registry Service
3. ✅ Update build.gradle with SDK coordinates
4. ✅ Uncomment template code in 4 Java files
5. ✅ Update imports with actual SDK packages
6. ✅ Run `./gradlew bootRun`
7. ✅ Test with `sample-requests.http`

---

**Generated**: November 20, 2024
**Project**: Event Registry Client Demo
**Version**: 1.0.0

