# Client Demo - Latest SDK Integration

## 🚀 Quick Start Guide

This application has been **updated to use the latest generated SDKs** with Spring Boot auto-configuration.

### What Changed

✅ **No manual configuration needed** - SDK auto-configures everything  
✅ **Simplified integration** - Just inject and use  
✅ **Updated event models** - Uses proper OrderCreated schema  
✅ **Better logging** - Clear, formatted output  
✅ **Production-ready** - Error handling and best practices

### Prerequisites

1. **Java 21+**
2. **RabbitMQ** running on localhost:5672
3. **Event Registry Service** running on localhost:8080
4. **Latest SDKs** published to Maven Local

## 🎯 Step-by-Step Setup

### 1. Generate Latest SDKs

**Using Postman (Recommended):**

1. Import `../Event-Registry-Service.postman_collection.json`
2. Run these 5 requests:
   - Create Project - E-Commerce ✓
   - Register Event - Order Created ✓
   - Add Event Version - Order Created v1.0.0 ✓
   - Generate Producer SDK ✓
   - Generate Consumer SDK ✓

### 2. Publish SDKs to Maven Local

```bash
# From project root
cd generated-sdks/ecommerce-platform/producer-sdk
gradle publishToMavenLocal

cd ../consumer-sdk
gradle publishToMavenLocal
```

### 3. Build and Run

```bash
cd client-demo
./gradlew clean build --refresh-dependencies
./gradlew bootRun
```

### 4. Test It!

```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST-12345",
    "items": [
      {"productId": "PROD-001", "quantity": 2, "price": 29.99}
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

## 📊 What You'll See

**Producer logs:**
```
╔═══════════════════════════════════════════════════════════╗
║          CREATING ORDER                                   ║
╚═══════════════════════════════════════════════════════════╝
Customer ID: CUST-12345
Generated Order ID: ORD-A7B2C4D6
Total Amount: $59.98
✓ OrderCreatedEvent published successfully
```

**Consumer logs:**
```
╔═══════════════════════════════════════════════════════════╗
║          ORDER CREATED EVENT RECEIVED                     ║
╚═══════════════════════════════════════════════════════════╝
Order ID: ORD-A7B2C4D6
Customer ID: CUST-12345
Status: PENDING
Total Amount: $59.98
✓ Order processing workflow completed
```

## 📚 Full Documentation

- **[SDK_INTEGRATION_GUIDE.md](./SDK_INTEGRATION_GUIDE.md)** - Complete integration guide
- **[../POSTMAN_COLLECTIONS_README.md](../POSTMAN_COLLECTIONS_README.md)** - Postman collections
- **[README.md](./README.md)** - Previous version documentation

## 🔧 Configuration

**Default (no configuration needed):**
```yaml
spring:
  application:
    name: client-demo
server:
  port: 8081
```

**Custom RabbitMQ (optional):**
```yaml
sdk:
  rabbitmq:
    host: your-rabbitmq-host
    port: 5672
    username: youruser
    password: yourpass
```

## 🐛 Troubleshooting

**SDK Not Found?**
```bash
cd ../generated-sdks/ecommerce-platform/producer-sdk
gradle publishToMavenLocal
cd ../../../client-demo
./gradlew clean build --refresh-dependencies
```

**RabbitMQ Connection Failed?**
```bash
docker start rabbitmq
# or
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

**Need More Help?**  
See [SDK_INTEGRATION_GUIDE.md](./SDK_INTEGRATION_GUIDE.md) for detailed troubleshooting.

---

**Happy Event Streaming! 🚀**

