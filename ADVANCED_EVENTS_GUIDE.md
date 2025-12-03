# Advanced Events Demo - User Guide

This guide explains how to use the **Advanced-Events-Demo.postman_collection.json** to explore different event types and scenarios across multiple business domains.

## 📋 Overview

This collection demonstrates **13 different event types** across **4 business domains**:

### 🏢 Business Domains Covered

1. **Inventory Management** - Stock tracking, alerts, and warehouse operations
2. **Shipping & Logistics** - Shipment creation, tracking, and delivery updates
3. **Notification Service** - Multi-channel notifications (Email, SMS, Push)
4. **Analytics Platform** - User activity tracking and conversion metrics

## 🚀 Quick Start

### Step 1: Import the Collection

1. Open Postman
2. Click **Import** button
3. Select `Advanced-Events-Demo.postman_collection.json`
4. The collection will appear in your workspace

### Step 2: Set Base URL

The collection uses a variable `{{baseUrl}}` which defaults to `http://localhost:8080`. 

To change it:
- Click on the collection name → **Variables** tab
- Update the `baseUrl` value if your service runs on a different port

### Step 3: Run in Sequence

The collection is organized in **6 sections** that should be executed in order:

## 📂 Collection Structure

### 1️⃣ Setup - Create Projects (Run First!)

This folder creates 4 different projects:

| Request | Project Name | Group ID | Description |
|---------|-------------|----------|-------------|
| Create Inventory Management Project | `inventory-management` | `com.example.inventory` | Stock and warehouse management |
| Create Shipping & Logistics Project | `shipping-logistics` | `com.example.shipping` | Shipment and delivery tracking |
| Create Notification Service Project | `notification-service` | `com.example.notifications` | Multi-channel notifications |
| Create Analytics Platform Project | `analytics-platform` | `com.example.analytics` | User behavior and metrics |

**💡 Tip:** Each request automatically saves the `projectId` to collection variables for use in subsequent requests.

---

### 2️⃣ Inventory Events

**Events Registered:**

#### 📦 **inventory.stock.updated**
Tracks all stock level changes in the warehouse.

**Schema includes:**
- Product ID and SKU
- Warehouse location
- Previous vs Current quantity
- Change reason (SALE, RESTOCK, RETURN, ADJUSTMENT, DAMAGED, TRANSFER)
- Metadata (who made the change, related order)

#### ⚠️ **inventory.low.stock.alert**
Alert when stock falls below threshold (fanout enabled for multiple listeners).

#### 📥 **inventory.product.restocked**
Notification when products are restocked.

**Use Cases:**
- Automatic reordering systems
- Warehouse management
- Sales reporting
- Fraud detection (unusual stock movements)

---

### 3️⃣ Shipping & Logistics Events

**Events Registered:**

#### 🚚 **shipping.shipment.created**
Emitted when a new shipment is created.

**Schema includes:**
- Shipment ID and tracking number
- Carrier info (UPS, FedEx, DHL, USPS, LOCAL_COURIER)
- Service type (STANDARD, EXPRESS, OVERNIGHT, TWO_DAY, ECONOMY)
- Origin and destination addresses
- Items with weight details
- Estimated delivery date

#### 📍 **shipping.delivery.status.updated**
Real-time tracking updates (fanout enabled).

#### ✅ **shipping.package.delivered**
Confirmation of successful delivery (fanout enabled).

**Use Cases:**
- Customer tracking portals
- Automated delivery notifications
- Logistics analytics
- Carrier performance monitoring

---

### 4️⃣ Notification Events

**Events Registered:**

#### 📧 **notification.email.sent**
Tracks all email notifications.

**Schema includes:**
- Recipient details
- Email subject and template
- Category (TRANSACTIONAL, MARKETING, NOTIFICATION, ALERT, SYSTEM)
- Provider (SendGrid, AWS SES, Mailgun, Postmark)
- Metadata (user ID, campaign ID, trigger)

#### 📱 **notification.sms.sent**
SMS notification tracking.

#### 🔔 **notification.push.sent**
Push notification tracking (fanout enabled).

**Use Cases:**
- Notification audit trail
- Campaign analytics
- Delivery rate monitoring
- Multi-channel orchestration

---

### 5️⃣ Analytics Events

**Events Registered:**

#### 👤 **analytics.user.activity**
Comprehensive user activity tracking.

**Schema includes:**
- Activity type (PAGE_VIEW, CLICK, SEARCH, ADD_TO_CART, CHECKOUT, LOGIN, LOGOUT, DOWNLOAD)
- Page information (URL, title, referrer)
- Device details (type, OS, browser, screen resolution)
- Location data (country, city, timezone, IP)
- Custom metadata

#### 🛍️ **analytics.product.viewed**
Product view tracking (fanout enabled).

#### 💰 **analytics.conversion.completed**
Conversion tracking (fanout enabled).

**Use Cases:**
- User behavior analysis
- A/B testing
- Funnel analysis
- Personalization engines
- Business intelligence

---

### 6️⃣ SDK Generation

Generate SDKs for each domain:

| Request | SDK Type | Project | Events Included |
|---------|----------|---------|-----------------|
| Generate Producer SDK - Inventory | PRODUCER | Inventory | All 3 inventory events |
| Generate Consumer SDK - Shipping | CONSUMER | Shipping | All 3 shipping events |
| Generate Producer SDK - Notifications | PRODUCER | Notifications | All 3 notification events |
| Generate Consumer SDK - Analytics | CONSUMER | Analytics | All 3 analytics events |

**📦 What You Get:**
- Ready-to-use Spring Boot SDK
- Maven coordinates for easy integration
- Auto-configuration
- Type-safe event models
- Connection management

---

### 7️⃣ Verification & Testing

Quick checks to verify your setup:

- **List All Projects** - See all 4 created projects
- **Get [Domain] Events** - View events for each domain
- **Get Inventory SDKs** - Check generated SDKs
- **Health Check** - Verify service is running

## 🎯 Recommended Workflows

### Workflow 1: Complete Setup (First Time)

Execute these folders in order:
1. ✅ **Setup - Create Projects** (all 4 requests)
2. ✅ **Inventory Events** (all 4 requests)
3. ✅ **Shipping & Logistics Events** (all 4 requests)
4. ✅ **Notification Events** (all 4 requests)
5. ✅ **Analytics Events** (all 4 requests)
6. ✅ **SDK Generation** (generate SDKs as needed)
7. ✅ **Verification & Testing** (confirm everything works)

**⏱️ Time:** ~5-10 minutes

### Workflow 2: Single Domain Testing

If you only want to test one domain:
1. Run **Setup - Create Projects** → Select the project you need
2. Run the corresponding event folder
3. Generate SDK for that project
4. Use verification endpoints

**⏱️ Time:** ~2 minutes

### Workflow 3: SDK Generation Only

If projects and events already exist:
1. Go to **SDK Generation** folder
2. Run the SDK generation request for your domain
3. Check console output for Maven coordinates and SDK path

**⏱️ Time:** ~30 seconds per SDK

## 🧪 Testing Event Publishing

After generating SDKs, you can test event publishing:

### Example: Publishing Stock Update Event

```java
@Autowired
private StockUpdatedProducer stockUpdatedProducer;

public void handleSale(String productId, int quantity) {
    StockUpdated event = StockUpdated.builder()
        .productId(productId)
        .sku("SKU-12345")
        .warehouseId("WH-001")
        .previousQuantity(100)
        .currentQuantity(100 - quantity)
        .changeReason("SALE")
        .timestamp(OffsetDateTime.now())
        .build();
    
    stockUpdatedProducer.publish(event);
}
```

### Example: Consuming Shipment Events

```java
@Component
public class ShipmentTracker {
    
    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleShipmentCreated(ShipmentCreated event) {
        log.info("New shipment: {} with tracking {}", 
            event.getShipmentId(), 
            event.getTrackingNumber());
        
        // Update tracking system
        // Send customer notification
    }
}
```

## 📊 Event Schema Highlights

### Rich Data Models

All events include:
- ✅ **Type safety** - Strongly typed fields
- ✅ **Validation** - Required fields enforced
- ✅ **Enums** - Predefined values for status fields
- ✅ **Nested objects** - Complex data structures
- ✅ **Timestamps** - ISO 8601 date-time format
- ✅ **Metadata** - Extensible custom fields

### JSON Schema Validation

All events use **JSON Schema Draft-07** for validation, ensuring:
- Data consistency
- Type checking
- Format validation (email, date-time, UUID)
- Required field enforcement

## 🔍 Troubleshooting

### Issue: Variables not being set

**Solution:** 
- Make sure you run requests in the **Setup** folder first
- Check the **Console** tab in Postman for variable values
- Verify the response status is `201 Created`

### Issue: SDK generation fails

**Possible causes:**
1. Event doesn't have a schema version
2. Project ID variable not set
3. Event names don't match registered events

**Solution:**
- Run event registration requests first
- Add schema versions for events
- Double-check event names (case-sensitive)

### Issue: Cannot find generated SDK

**Solution:**
- Check the response body for `sdkPath`
- Look in `generated-sdks/{projectName}/{sdkType}-sdk/`
- Verify the Event Registry Service is running

## 💡 Advanced Tips

### 1. Use Postman Environments

Create different environments for:
- **Local Development** - `http://localhost:8080`
- **Staging** - `https://staging.example.com`
- **Production** - `https://api.example.com`

### 2. Run Collections with Newman

Automate testing with Newman (Postman CLI):

```bash
newman run Advanced-Events-Demo.postman_collection.json \
  --environment your-environment.json \
  --reporters cli,json
```

### 3. Chain Requests

The collection automatically chains requests using test scripts:
- Project IDs are auto-saved
- Event IDs are captured
- SDK IDs are stored

### 4. Add Custom Events

To add your own events:
1. Duplicate an existing event registration request
2. Modify the event name, exchange, and routing key
3. Update the schema to match your data model
4. Generate SDK with the new event

## 📚 Related Documentation

- **[API_EXAMPLES.md](./API_EXAMPLES.md)** - Detailed API usage examples
- **[SDK_USAGE_GUIDE.md](./SDK_USAGE_GUIDE.md)** - SDK integration guide
- **[POSTMAN_GUIDE.md](./POSTMAN_GUIDE.md)** - General Postman usage
- **[QUICKSTART.md](./QUICKSTART.md)** - Quick start guide

## 🎓 Learning Path

### Beginner
1. Use this collection to explore different event types
2. Understand JSON Schema validation
3. Generate and inspect SDKs

### Intermediate
1. Customize event schemas for your domain
2. Create consumer applications
3. Implement error handling

### Advanced
1. Design event-driven architectures
2. Implement saga patterns
3. Build event sourcing systems

## 🤝 Contributing

Have ideas for additional events or domains? Consider adding:
- 💳 **Payment Events** - Transaction processing, refunds, chargebacks
- 🎫 **Ticket Management** - Support tickets, escalations
- 🔐 **Security Events** - Login attempts, suspicious activity
- 📦 **Subscription Events** - Plan changes, renewals, cancellations
- 🏷️ **Marketing Events** - Campaign triggers, lead scoring

## 📞 Support

If you encounter issues:
1. Check the **Verification & Testing** folder
2. Review the service logs
3. Validate your event schemas at [JSON Schema Validator](https://www.jsonschemavalidator.net/)

---

**Happy Event Streaming! 🚀**

