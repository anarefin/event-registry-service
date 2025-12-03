# Advanced Events Demo - Quick Start

## 🚀 5-Minute Complete Setup

### Prerequisites
- ✅ Event Registry Service running on `http://localhost:8080`
- ✅ Postman installed
- ✅ Collection imported: `Advanced-Events-Demo.postman_collection.json`

---

## 📋 Execute in This Order

### Phase 1: Create Projects (30 seconds)

Run these 4 requests from **"Setup - Create Projects"** folder:

```
1. Create Inventory Management Project ✓
2. Create Shipping & Logistics Project ✓
3. Create Notification Service Project ✓
4. Create Analytics Platform Project ✓
```

**✅ Success Check:** Each request should return `201 Created` and auto-save project IDs.

---

### Phase 2: Register Events (2 minutes)

#### Inventory Events (4 requests)
```
1. Register - Stock Updated Event ✓
2. Add Schema - Stock Updated v1.0.0 ✓
3. Register - Low Stock Alert Event ✓
4. Register - Product Restocked Event ✓
```

#### Shipping Events (4 requests)
```
1. Register - Shipment Created Event ✓
2. Add Schema - Shipment Created v1.0.0 ✓
3. Register - Delivery Status Updated Event ✓
4. Register - Package Delivered Event ✓
```

#### Notification Events (4 requests)
```
1. Register - Email Sent Event ✓
2. Add Schema - Email Sent v1.0.0 ✓
3. Register - SMS Sent Event ✓
4. Register - Push Notification Sent Event ✓
```

#### Analytics Events (4 requests)
```
1. Register - User Activity Event ✓
2. Add Schema - User Activity v1.0.0 ✓
3. Register - Product Viewed Event ✓
4. Register - Conversion Event ✓
```

**✅ Success Check:** All requests return `201 Created` with event IDs.

---

### Phase 3: Generate SDKs (1 minute)

Run these 4 requests from **"SDK Generation"** folder:

```
1. Generate Producer SDK - Inventory ✓
2. Generate Consumer SDK - Shipping ✓
3. Generate Producer SDK - Notifications (All Channels) ✓
4. Generate Consumer SDK - Analytics ✓
```

**✅ Success Check:** Response includes:
- ✅ SDK ID
- ✅ Maven coordinates (e.g., `com.example.inventory:inventory-management-producer-sdk:1.0.0`)
- ✅ SDK path (e.g., `generated-sdks/inventory-management/producer-sdk/`)

**📦 Check Console Output:**
```
✅ Producer SDK ID: abc-123
📦 Maven Coordinates: com.example.inventory:inventory-management-producer-sdk:1.0.0
📁 SDK Path: generated-sdks/inventory-management/producer-sdk/
```

---

### Phase 4: Verify Setup (30 seconds)

Run these requests from **"Verification & Testing"** folder:

```
1. Health Check ✓
2. List All Projects ✓
3. Get Inventory Events ✓
4. Get Shipping Events ✓
5. Get Notification Events ✓
6. Get Analytics Events ✓
7. Get Inventory SDKs ✓
```

**✅ Success Check:**
- Health Check returns `200 OK` with `"status": "UP"`
- List All Projects shows 4 projects
- Each event list shows multiple events
- SDK list shows generated SDKs

---

## 🎯 Quick Test Scenarios

### Scenario 1: Test Single Domain (Inventory)

**Time: 2 minutes**

```
1. Setup → Create Inventory Management Project
2. Inventory Events → Run all 4 requests
3. SDK Generation → Generate Producer SDK - Inventory
4. Verification → Get Inventory Events
```

### Scenario 2: Test Multi-Channel Notifications

**Time: 2 minutes**

```
1. Setup → Create Notification Service Project
2. Notification Events → Run all 4 requests
3. SDK Generation → Generate Producer SDK - Notifications
4. Verification → Get Notification Events
```

### Scenario 3: Test Shipping Tracking

**Time: 2 minutes**

```
1. Setup → Create Shipping & Logistics Project
2. Shipping Events → Run all 4 requests
3. SDK Generation → Generate Consumer SDK - Shipping
4. Verification → Get Shipping Events
```

---

## 🔍 What to Check After Each Phase

### After Creating Projects
```bash
# Check project was created
GET http://localhost:8080/api/projects

# Look for your projects in the response:
{
  "id": "proj-123",
  "name": "inventory-management",
  "groupId": "com.example.inventory"
}
```

### After Registering Events
```bash
# Check events were registered
GET http://localhost:8080/api/projects/{projectId}/events

# Look for your events:
{
  "id": "event-456",
  "name": "inventory.stock.updated",
  "exchange": "inventory.events"
}
```

### After Adding Schemas
```bash
# Check schema was added
GET http://localhost:8080/api/events/{eventId}/versions

# Look for version:
{
  "version": "1.0.0",
  "schema": { ... }
}
```

### After Generating SDKs
```bash
# Check SDK was generated
GET http://localhost:8080/api/projects/{projectId}/sdks

# Look for SDK info:
{
  "id": "sdk-789",
  "mavenCoordinates": "com.example.inventory:inventory-management-producer-sdk:1.0.0",
  "sdkPath": "generated-sdks/inventory-management/producer-sdk/"
}
```

---

## 📂 Find Your Generated SDKs

After SDK generation, find your SDKs here:

```
freemarker-demo/
└── generated-sdks/
    ├── inventory-management/
    │   └── producer-sdk/
    │       ├── src/main/java/...
    │       ├── build.gradle
    │       └── README.md
    ├── shipping-logistics/
    │   └── consumer-sdk/
    │       ├── src/main/java/...
    │       ├── build.gradle
    │       └── README.md
    ├── notification-service/
    │   └── producer-sdk/
    │       └── ...
    └── analytics-platform/
        └── consumer-sdk/
            └── ...
```

---

## 💡 Pro Tips

### Tip 1: Use Postman Runner
1. Click on collection name
2. Click **Run** button
3. Select all requests or specific folder
4. Click **Run Advanced Events Demo**

### Tip 2: Check Variables
Click on collection → **Variables** tab to see all saved IDs:
- `inventoryProjectId`
- `shippingProjectId`
- `notificationProjectId`
- `analyticsProjectId`
- `inventoryEventId`
- etc.

### Tip 3: View Console
**View → Show Postman Console** to see:
- ✅ Saved variable values
- 📦 Maven coordinates
- 📁 SDK paths
- ❌ Any errors

### Tip 4: Export Environment
Save your variables for later:
1. **Environments** → **Create Environment**
2. Name it "Advanced Events - Local"
3. Add variables with saved values
4. Export and share with team

---

## 🎨 Event Schema Examples

### Stock Updated Event Payload
```json
{
  "productId": "PROD-12345",
  "sku": "SKU-ABC-001",
  "warehouseId": "WH-CENTRAL",
  "previousQuantity": 150,
  "currentQuantity": 145,
  "changeReason": "SALE",
  "timestamp": "2025-11-25T10:30:00Z",
  "metadata": {
    "updatedBy": "system",
    "orderId": "ORD-78910"
  }
}
```

### Shipment Created Event Payload
```json
{
  "shipmentId": "SHIP-98765",
  "trackingNumber": "1Z999AA10123456784",
  "orderId": "ORD-78910",
  "carrier": "UPS",
  "serviceType": "EXPRESS",
  "origin": {
    "warehouseId": "WH-CENTRAL",
    "city": "Chicago",
    "state": "IL",
    "country": "USA"
  },
  "destination": {
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "estimatedDeliveryDate": "2025-11-27T17:00:00Z",
  "items": [
    {
      "productId": "PROD-12345",
      "quantity": 5,
      "weight": 2.5,
      "weightUnit": "kg"
    }
  ],
  "createdAt": "2025-11-25T11:00:00Z"
}
```

### Email Sent Event Payload
```json
{
  "emailId": "EMAIL-55555",
  "recipientEmail": "customer@example.com",
  "recipientName": "John Doe",
  "subject": "Your order has been shipped!",
  "templateId": "order-shipped-template",
  "category": "TRANSACTIONAL",
  "sentAt": "2025-11-25T11:05:00Z",
  "provider": "SendGrid",
  "metadata": {
    "userId": "USER-123",
    "campaignId": null,
    "triggeredBy": "order-fulfillment-service"
  }
}
```

### User Activity Event Payload
```json
{
  "activityId": "ACT-99999",
  "userId": "USER-123",
  "sessionId": "SESS-456",
  "activityType": "ADD_TO_CART",
  "page": {
    "url": "https://shop.example.com/products/widget",
    "title": "Amazing Widget - Shop",
    "referrer": "https://shop.example.com/search"
  },
  "device": {
    "type": "MOBILE",
    "os": "iOS 17.1",
    "browser": "Safari",
    "screenResolution": "1170x2532"
  },
  "location": {
    "country": "USA",
    "city": "San Francisco",
    "timezone": "America/Los_Angeles",
    "ipAddress": "192.168.1.100"
  },
  "timestamp": "2025-11-25T11:10:00Z",
  "metadata": {
    "productId": "PROD-12345",
    "price": 29.99,
    "currency": "USD"
  }
}
```

---

## 🚨 Common Issues & Fixes

### Issue: "Project ID not set"
**Fix:** Run the project creation request first. Check Postman Console for saved IDs.

### Issue: "Event not found"
**Fix:** Run the event registration request before adding schemas or generating SDKs.

### Issue: "Schema validation failed"
**Fix:** Ensure your JSON schema is valid. Test at https://www.jsonschemavalidator.net/

### Issue: "SDK generation failed"
**Fix:** 
1. Verify event has a schema version
2. Check event name matches exactly (case-sensitive)
3. Ensure project ID variable is set

### Issue: "Connection refused"
**Fix:** Make sure Event Registry Service is running:
```bash
cd freemarker-demo
./gradlew bootRun
```

---

## 📊 Success Metrics

After completing all phases, you should have:

- ✅ **4 Projects** created
- ✅ **13 Events** registered
- ✅ **4 Event Schemas** added (1 per domain)
- ✅ **4 SDKs** generated (2 producer, 2 consumer)
- ✅ **All verification** tests passing

---

## 🎓 Next Steps

1. **Integrate SDKs** - Add generated SDKs to your Spring Boot apps
2. **Publish Events** - Use producer SDKs to publish events
3. **Consume Events** - Use consumer SDKs to listen for events
4. **Add More Events** - Extend with your own event types
5. **Monitor** - Set up observability for your event streams

---

## 📚 Learn More

- [ADVANCED_EVENTS_GUIDE.md](./ADVANCED_EVENTS_GUIDE.md) - Detailed guide
- [SDK_USAGE_GUIDE.md](./SDK_USAGE_GUIDE.md) - SDK integration examples
- [API_EXAMPLES.md](./API_EXAMPLES.md) - API documentation

---

**🎉 You're all set! Start building event-driven applications!**

