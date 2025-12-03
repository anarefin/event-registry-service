# Multi-Domain Testing Guide

## 🎯 Overview

The client-demo now supports testing **ALL 4 domains** from the Advanced-Events-Demo Postman collection:

1. 🏪 **Inventory Management** - Stock updates and warehouse operations
2. 🚚 **Shipping & Logistics** - Shipment tracking and delivery
3. 📢 **Notification Service** - Multi-channel notifications
4. 📊 **Analytics Platform** - User activity and metrics

Each domain has its own:
- ✅ Controller (REST API)
- ✅ Service (Business Logic + Producer SDK)
- ✅ Listener (Consumer SDK)
- ✅ DTOs (Request/Response models)

## 🚀 Quick Start: Test Any Domain

### Step 1: Generate SDKs for Your Domain

Using `Advanced-Events-Demo.postman_collection.json`:

#### For Inventory Management:
```
1. Setup → Create Inventory Management Project ✓
2. Inventory Events → Register all 4 events ✓
3. Inventory Events → Add Schema - Stock Updated v1.0.0 ✓
4. SDK Generation → Generate Producer SDK - Inventory ✓
5. SDK Generation → (Optional) Generate Consumer SDK - Inventory ✓
```

#### For Shipping & Logistics:
```
1. Setup → Create Shipping & Logistics Project ✓
2. Shipping Events → Register all 4 events ✓
3. Shipping Events → Add Schema - Shipment Created v1.0.0 ✓
4. SDK Generation → Generate Producer/Consumer SDK - Shipping ✓
```

#### For Notifications:
```
1. Setup → Create Notification Service Project ✓
2. Notification Events → Register all 4 events ✓
3. Notification Events → Add Schema - Email Sent v1.0.0 ✓
4. SDK Generation → Generate Producer SDK - Notifications ✓
```

#### For Analytics:
```
1. Setup → Create Analytics Platform Project ✓
2. Analytics Events → Register all 4 events ✓
3. Analytics Events → Add Schema - User Activity v1.0.0 ✓
4. SDK Generation → Generate Consumer SDK - Analytics ✓
```

### Step 2: Publish SDKs to Maven Local

```bash
# Example for Inventory
cd generated-sdks/inventory-management/producer-sdk
gradle publishToMavenLocal

cd ../consumer-sdk
gradle publishToMavenLocal
```

### Step 3: Update build.gradle

Add the SDK dependency:

```gradle
dependencies {
    // Existing OrderCreated SDK
    implementation 'com.example.ecommerce:ecommerce-platform-producer-sdk:1.0.0'
    implementation 'com.example.ecommerce:ecommerce-platform-consumer-sdk:1.0.0'
    
    // Add your domain SDK
    implementation 'com.example.inventory:inventory-management-producer-sdk:1.0.0'
    implementation 'com.example.inventory:inventory-management-consumer-sdk:1.0.0'
}
```

### Step 4: Uncomment Domain Code

Each domain implementation has TODO comments. Uncomment and update imports:

**For Inventory:**
1. Open `service/InventoryService.java`
2. Uncomment EventPublisher injection and publishing code
3. Update imports with actual SDK package names
4. Open `listener/StockUpdatedEventListener.java`
5. Uncomment MessageListener implementation

### Step 5: Rebuild and Run

```bash
./gradlew clean build --refresh-dependencies
./gradlew bootRun
```

### Step 6: Test Your Domain!

```bash
# Test Inventory
curl -X POST http://localhost:8081/api/inventory/stock \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "PROD-12345",
    "sku": "SKU-ABC-001",
    "warehouseId": "WH-CENTRAL",
    "previousQuantity": 150,
    "currentQuantity": 145,
    "changeReason": "SALE"
  }'
```

## 📁 Project Structure

```
client-demo/src/main/java/com/example/clientdemo/
├── controller/
│   ├── OrderController.java          # ✅ E-commerce (working)
│   ├── InventoryController.java      # 🏪 Inventory (ready to activate)
│   ├── ShippingController.java       # 🚚 Shipping (TODO)
│   ├── NotificationController.java   # 📢 Notifications (TODO)
│   └── AnalyticsController.java      # 📊 Analytics (TODO)
├── service/
│   ├── OrderService.java             # ✅ E-commerce
│   ├── InventoryService.java         # 🏪 Inventory
│   ├── ShippingService.java          # 🚚 Shipping (TODO)
│   ├── NotificationService.java      # 📢 Notifications (TODO)
│   └── AnalyticsService.java         # 📊 Analytics (TODO)
├── listener/
│   ├── OrderEventListener.java       # ✅ E-commerce
│   ├── StockUpdatedEventListener.java # 🏪 Inventory
│   ├── ShipmentEventListener.java    # 🚚 Shipping (TODO)
│   ├── EmailSentEventListener.java   # 📢 Notifications (TODO)
│   └── UserActivityEventListener.java # 📊 Analytics (TODO)
└── dto/
    ├── Order*.java                    # ✅ E-commerce
    ├── Stock*.java                    # 🏪 Inventory
    └── ... (other DTOs)
```

## 🧪 Testing Each Domain

### 1. 🏪 Inventory Management

**Endpoint:** `POST /api/inventory/stock`

**Test Request:**
```bash
curl -X POST http://localhost:8081/api/inventory/stock \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "PROD-12345",
    "sku": "SKU-ABC-001",
    "warehouseId": "WH-CENTRAL",
    "previousQuantity": 150,
    "currentQuantity": 145,
    "changeReason": "SALE",
    "updatedBy": "system",
    "orderId": "ORD-78910"
  }'
```

**Expected Producer Logs:**
```
╔═══════════════════════════════════════════════════════════╗
║          UPDATING STOCK                                   ║
╚═══════════════════════════════════════════════════════════╝
Product ID: PROD-12345
SKU: SKU-ABC-001
Warehouse: WH-CENTRAL
Stock Change: 150 → 145 (SALE)
✓ StockUpdatedEvent published successfully
```

**Expected Consumer Logs:**
```
╔═══════════════════════════════════════════════════════════╗
║          STOCK UPDATED EVENT RECEIVED                     ║
╚═══════════════════════════════════════════════════════════╝
Product ID: PROD-12345
SKU: SKU-ABC-001
Stock Change: 150 → 145 (SALE)
⚠ Low stock alert! (if < 10 units)
✓ Stock update workflow completed
```

### 2. 🚚 Shipping & Logistics

**Endpoint:** `POST /api/shipping/shipment`

**Test Request:**
```bash
curl -X POST http://localhost:8081/api/shipping/shipment \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-78910",
    "carrier": "UPS",
    "serviceType": "EXPRESS",
    "destination": {
      "street": "123 Main St",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001",
      "country": "USA"
    }
  }'
```

### 3. 📢 Notification Service

**Endpoint:** `POST /api/notifications/email`

**Test Request:**
```bash
curl -X POST http://localhost:8081/api/notifications/email \
  -H "Content-Type: application/json" \
  -d '{
    "recipientEmail": "customer@example.com",
    "recipientName": "John Doe",
    "subject": "Your order has been shipped!",
    "templateId": "order-shipped-template",
    "category": "TRANSACTIONAL"
  }'
```

### 4. 📊 Analytics Platform

**Endpoint:** `POST /api/analytics/activity`

**Test Request:**
```bash
curl -X POST http://localhost:8081/api/analytics/activity \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER-123",
    "sessionId": "SESS-456",
    "activityType": "ADD_TO_CART",
    "page": {
      "url": "https://shop.example.com/products/widget",
      "title": "Amazing Widget"
    }
  }'
```

## 🔧 Configuration

### application.yml

Each domain can have its own configuration:

```yaml
sdk:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
  
  # Inventory Producer
  inventory-producer:
    exchange: inventory.events
    routing-key: inventory.stock.updated
  
  # Inventory Consumer
  inventory-consumer:
    exchange: inventory.events
    queue-name: client-demo.inventory.queue
    routing-key: inventory.stock.updated
  
  # Shipping Producer
  shipping-producer:
    exchange: shipping.events
    routing-key: shipping.shipment.created
  
  # Add more domains as needed...
```

## 🎯 Activation Checklist

For each domain you want to test:

- [ ] Generate SDKs using Postman collection
- [ ] Publish SDKs to Maven Local
- [ ] Add SDK dependency to build.gradle
- [ ] Uncomment service code (EventPublisher)
- [ ] Uncomment listener code (MessageListener)
- [ ] Update imports with actual SDK package names
- [ ] Rebuild: `./gradlew clean build --refresh-dependencies`
- [ ] Run: `./gradlew bootRun`
- [ ] Test with cURL or Postman
- [ ] Check producer logs
- [ ] Check consumer logs
- [ ] Verify in RabbitMQ UI

## 📊 Domain Comparison

| Domain | Events | Complexity | Use Cases |
|--------|--------|------------|-----------|
| **🏪 Inventory** | 3 | Medium | Stock management, warehouse ops |
| **🚚 Shipping** | 3 | Medium | Package tracking, delivery |
| **📢 Notifications** | 3 | Low | Email, SMS, Push notifications |
| **📊 Analytics** | 4 | High | User tracking, conversion metrics |

## 🎓 Learning Path

### Beginner: Start with Inventory
- Simplest domain to understand
- Clear business logic
- Easy to test and verify

### Intermediate: Add Shipping
- More complex data structures
- Real-world tracking scenarios
- Multiple status updates

### Advanced: Notifications + Analytics
- Multi-channel patterns
- High-volume event handling
- Complex data aggregation

## 💡 Best Practices

### 1. Test One Domain at a Time
- Generate SDKs for one domain
- Activate and test thoroughly
- Then move to next domain

### 2. Use Separate Queues
- Each consumer should have its own queue
- Prevents message interference
- Easier debugging

### 3. Check RabbitMQ UI
- Verify exchanges are created
- Check queue bindings
- Monitor message flow

### 4. Enable Debug Logging
```yaml
logging:
  level:
    com.example.inventory: DEBUG
    com.example.shipping: DEBUG
    com.example.notifications: DEBUG
    com.example.analytics: DEBUG
```

## 🐛 Troubleshooting

### Domain Not Working?

1. **Check SDK is published:**
   ```bash
   ls ~/.m2/repository/com/example/{domain}/
   ```

2. **Verify dependency in build.gradle:**
   ```gradle
   implementation 'com.example.inventory:inventory-management-producer-sdk:1.0.0'
   ```

3. **Check imports are correct:**
   ```java
   import com.example.inventory.inventorymanagement.publisher.EventPublisher;
   ```

4. **Rebuild with refresh:**
   ```bash
   ./gradlew clean build --refresh-dependencies
   ```

### Events Not Publishing?

1. Check EventPublisher is injected
2. Verify publishing code is uncommented
3. Check RabbitMQ is running
4. Review application logs for errors

### Events Not Consuming?

1. Check MessageListener is implemented
2. Verify @Component annotation is present
3. Check queue configuration
4. Verify routing key matches

## 📚 Next Steps

1. ✅ Test E-commerce domain (already working)
2. ✅ Activate Inventory domain
3. ⏭️ Activate Shipping domain
4. ⏭️ Activate Notifications domain
5. ⏭️ Activate Analytics domain
6. 🚀 Build multi-domain application!

## 🎉 Success!

When all domains are activated, you'll have:
- ✅ 4 different business domains
- ✅ 13+ event types
- ✅ Complete producer/consumer patterns
- ✅ Production-ready reference implementation
- ✅ Multi-domain event-driven architecture

---

**Happy Multi-Domain Testing! 🚀**

