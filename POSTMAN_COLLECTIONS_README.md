# 🚀 Postman Collections for Event Registry Service

## 📦 What's Included

This repository provides **3 production-ready Postman collections** to explore, test, and integrate with the Event Registry Service.

---

## 🎯 Collections Overview

### 1️⃣ Event Registry Service ⭐ **START HERE**
```
Event-Registry-Service.postman_collection.json
```

**Perfect for:** First-time users, learning basics

**Includes:**
- Create projects
- Register events (order, user, payment)
- Add event schemas
- Generate SDKs

**⏱️ Time:** 5 minutes

---

### 2️⃣ Advanced Events Demo 🏆 **COMPREHENSIVE**
```
Advanced-Events-Demo.postman_collection.json
```

**Perfect for:** Exploring real-world patterns, production scenarios

**Includes:**
- 4 business domains (13 events total)
- Rich event schemas
- Multiple SDK generations
- Complete verification suite

**Domains:**
- 🏪 Inventory Management (3 events)
- 🚚 Shipping & Logistics (3 events)
- 📢 Notifications (3 events)
- 📊 Analytics (4 events)

**⏱️ Time:** 5-10 minutes

---

### 3️⃣ Client Demo 🔌 **INTEGRATION**
```
client-demo/Client-Demo.postman_collection.json
```

**Perfect for:** Testing SDK integration, validating generated code

**Includes:**
- Order creation endpoints
- Multiple test scenarios
- Automated assertions

**⏱️ Time:** 2 minutes (requires client-demo running)

---

## 🗺️ Quick Navigation

```
┌─────────────────────────────────────────────────────────────┐
│                   YOUR LEARNING PATH                         │
└─────────────────────────────────────────────────────────────┘

START HERE
    ↓
┌───────────────────────────┐
│ Event Registry Service    │  ← Learn Basics
│ (5 min)                   │
└───────────────────────────┘
    ↓
┌───────────────────────────┐
│ Advanced Events Demo      │  ← Explore Patterns
│ (10 min)                  │
└───────────────────────────┘
    ↓
┌───────────────────────────┐
│ Client Demo               │  ← Test Integration
│ (2 min)                   │
└───────────────────────────┘
    ↓
BUILD YOUR APP! 🚀
```

---

## 📋 Quick Start: 3 Simple Steps

### Step 1: Import Collection
1. Open Postman
2. Click **Import**
3. Drop the JSON file
4. ✅ Done!

### Step 2: Start the Service
```bash
cd freemarker-demo
./gradlew bootRun
```

Service starts on: `http://localhost:8080`

### Step 3: Run Requests
Execute folders in order:
1. Setup/Projects
2. Events
3. Event Versions (Schemas)
4. SDK Generation

---

## 🎯 Choose Your Path

### Path 1: I'm New Here (Beginner)
```
Collection: Event Registry Service
Time: 5 minutes
Goal: Understand core concepts

Steps:
1. Import Event-Registry-Service.postman_collection.json
2. Run folder "1. Projects"
3. Run folder "2. Events"
4. Run folder "3. Event Versions"
5. Run folder "4. SDK Generation"
```

**📚 Read:** [QUICKSTART.md](./QUICKSTART.md)

---

### Path 2: I Want to Explore (Intermediate)
```
Collection: Advanced Events Demo
Time: 10 minutes
Goal: Explore different event types and domains

Steps:
1. Import Advanced-Events-Demo.postman_collection.json
2. Read ADVANCED_EVENTS_QUICKSTART.md
3. Execute Phase 1-4
4. Explore generated SDKs
```

**📚 Read:** [ADVANCED_EVENTS_QUICKSTART.md](./ADVANCED_EVENTS_QUICKSTART.md)

---

### Path 3: I'm Ready to Integrate (Advanced)
```
Collection: All three
Time: 15 minutes
Goal: Complete understanding + integration testing

Steps:
1. Complete Event Registry Service collection
2. Complete Advanced Events Demo collection
3. Start client-demo: cd client-demo && ./gradlew bootRun
4. Run Client Demo collection
5. Inspect generated SDKs in generated-sdks/
```

**📚 Read:** [SDK_USAGE_GUIDE.md](./SDK_USAGE_GUIDE.md)

---

## 📊 Event Type Reference

### Basic Events (Event Registry Collection)
| Event | Domain | Schema | Complexity |
|-------|--------|--------|------------|
| order.created | E-commerce | ✅ | Medium |
| user.registered | User Mgmt | ✅ | Simple |
| payment.processed | Payments | - | Simple |

### Advanced Events (Advanced Events Collection)

#### 🏪 Inventory
| Event | Description | Real-world Use |
|-------|-------------|----------------|
| inventory.stock.updated | Track stock changes | Auto-reorder, analytics |
| inventory.low.stock.alert | Alert on low stock | Prevent stockouts |
| inventory.product.restocked | Restock notification | Customer alerts |

#### 🚚 Shipping
| Event | Description | Real-world Use |
|-------|-------------|----------------|
| shipping.shipment.created | New shipment | Customer notification |
| shipping.delivery.status.updated | Tracking update | Real-time tracking |
| shipping.package.delivered | Delivery confirmed | Customer confirmation |

#### 📢 Notifications
| Event | Description | Real-world Use |
|-------|-------------|----------------|
| notification.email.sent | Email delivery | Audit trail |
| notification.sms.sent | SMS delivery | Campaign tracking |
| notification.push.sent | Push notification | App engagement |

#### 📊 Analytics
| Event | Description | Real-world Use |
|-------|-------------|----------------|
| analytics.user.activity | User actions | Behavior analysis |
| analytics.product.viewed | Product views | Recommendations |
| analytics.conversion.completed | Conversions | ROI tracking |

---

## 🎨 Example Workflows

### Workflow 1: Quick Demo (5 min)
**Goal:** Show someone how the service works

```
Collection: Event Registry Service

Run in order:
1. Create Project - E-Commerce          ✓
2. Register Event - Order Created       ✓
3. Add Event Version - v1.0.0          ✓
4. Generate Producer SDK               ✓
5. Check generated-sdks/ folder        ✓
```

**Show them:** Generated SDK with type-safe classes

---

### Workflow 2: Build Inventory System (10 min)
**Goal:** Create complete inventory event system

```
Collection: Advanced Events Demo

Run in order:
1. Create Inventory Management Project  ✓
2. Register all 3 inventory events     ✓
3. Add Stock Updated schema            ✓
4. Generate Producer SDK               ✓
```

**Result:** Ready-to-use inventory SDK

---

### Workflow 3: Multi-Domain Setup (15 min)
**Goal:** Setup multiple domains for microservices

```
Collection: Advanced Events Demo

Run all requests in:
1. Setup - Create Projects             ✓
2. All event folders                   ✓
3. SDK Generation (all 4)              ✓
```

**Result:** 4 SDKs for different services

---

## 💻 Generated SDK Examples

### After Running Collections, You Get:

```
generated-sdks/
├── ecommerce-platform/
│   ├── producer-sdk/
│   │   ├── src/main/java/
│   │   │   └── com/example/ecommerce/
│   │   │       ├── model/
│   │   │       │   ├── OrderCreated.java
│   │   │       │   └── PaymentProcessed.java
│   │   │       └── producer/
│   │   │           ├── OrderCreatedProducer.java
│   │   │           └── PaymentProcessedProducer.java
│   │   ├── build.gradle
│   │   └── README.md
│   └── consumer-sdk/
│       └── ...
│
├── inventory-management/
│   └── producer-sdk/
│       ├── src/main/java/
│       │   └── com/example/inventory/
│       │       ├── model/
│       │       │   └── StockUpdated.java
│       │       └── producer/
│       │           └── StockUpdatedProducer.java
│       ├── build.gradle
│       └── README.md
│
└── shipping-logistics/
    └── consumer-sdk/
        └── ...
```

---

## 🧪 Test & Verify

### Quick Health Check
```bash
# Check service is running
curl http://localhost:8080/actuator/health

# Should return:
{"status":"UP"}
```

### Verify Projects Created
```bash
# List all projects
curl http://localhost:8080/api/projects

# Should show your created projects
```

### Check Generated SDKs
```bash
# List directory
ls -la generated-sdks/

# You should see folders for each project
```

---

## 📚 Documentation Index

| Document | What You'll Learn | Time |
|----------|-------------------|------|
| **[COLLECTIONS_SUMMARY.md](./COLLECTIONS_SUMMARY.md)** | Detailed comparison of all collections | 10 min read |
| **[ADVANCED_EVENTS_GUIDE.md](./ADVANCED_EVENTS_GUIDE.md)** | Complete guide to Advanced Events | 15 min read |
| **[ADVANCED_EVENTS_QUICKSTART.md](./ADVANCED_EVENTS_QUICKSTART.md)** | Quick reference card | 5 min read |
| **[SDK_USAGE_GUIDE.md](./SDK_USAGE_GUIDE.md)** | How to use generated SDKs | 15 min read |
| **[API_EXAMPLES.md](./API_EXAMPLES.md)** | API reference and examples | 20 min read |
| **[POSTMAN_GUIDE.md](./POSTMAN_GUIDE.md)** | Postman tips and tricks | 10 min read |

---

## 🎓 Learning Resources

### Video Tutorials (Suggested)
1. **Intro:** Run Event Registry Service collection (5 min)
2. **Deep Dive:** Explore Advanced Events Demo (15 min)
3. **Integration:** Use Client Demo collection (10 min)

### Hands-on Exercises
1. ✅ Create your first project and event
2. ✅ Register 3 events with different exchanges
3. ✅ Add schemas for all events
4. ✅ Generate both producer and consumer SDKs
5. ✅ Integrate SDK into Spring Boot app

---

## 💡 Pro Tips

### Tip 1: Use Variables
All collections use variables for easy configuration:
- `baseUrl` - Service endpoint
- `projectId` - Auto-saved after project creation
- `eventId` - Auto-saved after event registration

**View them:** Click collection → Variables tab

### Tip 2: Check Console Output
Enable Postman Console to see:
- Saved variable values
- Generated Maven coordinates
- SDK file paths

**Enable:** View → Show Postman Console

### Tip 3: Run Entire Folders
Don't click one by one:
1. Right-click on folder name
2. Select "Run folder"
3. All requests execute in order

### Tip 4: Export Environment
Save your variables for reuse:
1. Create new environment
2. Copy variables from collection
3. Export and share with team

### Tip 5: Use Newman for CI/CD
Automate testing:
```bash
npm install -g newman
newman run Advanced-Events-Demo.postman_collection.json \
  --reporters cli,json,html
```

---

## 🚨 Common Issues

### Issue: Service not responding
```bash
# Check if service is running
ps aux | grep java

# Restart service
cd freemarker-demo
./gradlew bootRun
```

### Issue: Variables not set
**Solution:** Run requests in order. Setup/Project requests must run first.

### Issue: SDK generation fails
**Solution:** Ensure events have schemas added before generating SDKs.

### Issue: Client demo fails
**Solution:** Make sure client-demo app is running on port 8081:
```bash
cd client-demo
./gradlew bootRun
```

---

## 🎯 Success Checklist

After completing all collections, you should have:

- ✅ Multiple projects created
- ✅ Events registered with schemas
- ✅ Generated SDKs in `generated-sdks/` folder
- ✅ Understanding of event-driven patterns
- ✅ Ready to build your own event-driven app

---

## 🚀 Next Steps

### 1. Explore Generated Code
```bash
cd generated-sdks/
ls -la
# Check out the generated Spring Boot SDKs
```

### 2. Integrate SDK
Add to your `build.gradle`:
```gradle
dependencies {
    implementation files('../generated-sdks/your-project/producer-sdk')
}
```

### 3. Use in Your Code
```java
@Autowired
private OrderCreatedProducer orderProducer;

public void createOrder(Order order) {
    OrderCreated event = OrderCreated.builder()
        .orderId(order.getId())
        .customerId(order.getCustomerId())
        // ... set other fields
        .build();
    
    orderProducer.publish(event);
}
```

### 4. Run Client Demo
See real integration in action:
```bash
cd client-demo
./gradlew bootRun
# Use Client Demo collection to test
```

### 5. Build Your Own
Create your own events:
1. Design event schema
2. Use collection to register
3. Generate SDK
4. Integrate and publish!

---

## 📞 Need Help?

### Quick Reference
- **Service:** http://localhost:8080
- **Client Demo:** http://localhost:8081
- **Health:** http://localhost:8080/actuator/health

### Documentation
- All guides in repository root
- README.md for service overview
- API_EXAMPLES.md for detailed API docs

### Check Logs
```bash
# Service logs
cd freemarker-demo
./gradlew bootRun

# Client demo logs
cd client-demo
./gradlew bootRun
```

---

## 🎉 You're Ready!

You now have everything you need to:
- ✅ Create event-driven architectures
- ✅ Generate type-safe SDKs
- ✅ Build microservices with event communication
- ✅ Implement real-world event patterns

**Start with:** `Event-Registry-Service.postman_collection.json`

**Happy Building! 🚀**

---

## 📄 Collection Files

| File | Location | Size |
|------|----------|------|
| Event Registry Service | `./Event-Registry-Service.postman_collection.json` | ~15 KB |
| Advanced Events Demo | `./Advanced-Events-Demo.postman_collection.json` | ~45 KB |
| Client Demo | `./client-demo/Client-Demo.postman_collection.json` | ~8 KB |

---

**Last Updated:** November 25, 2025
**Version:** 1.0.0
**Maintained by:** Event Registry Service Team

