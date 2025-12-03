# Postman Collections Summary

## 📦 Available Collections

This repository includes **3 comprehensive Postman collections** for testing and exploring the Event Registry Service:

---

## 1. Event Registry Service Collection
**File:** `Event-Registry-Service.postman_collection.json`

### Purpose
Main collection demonstrating core functionality and basic event types (Orders, Users, Payments).

### What's Included
- ✅ Project management (Create, Read, List)
- ✅ Event registration (order.created, user.registered, payment.processed)
- ✅ Event versioning
- ✅ SDK generation (Producer & Consumer)
- ✅ Health monitoring

### Best For
- Getting started with the service
- Learning basic workflows
- E-commerce use cases
- Understanding SDK generation

### Events Covered
| Event | Type | Exchange | Fanout |
|-------|------|----------|--------|
| order.created | Order Management | ecommerce.orders | No |
| user.registered | User Service | user.events | No |
| payment.processed | Payment | ecommerce.payments | Yes |

### Time to Complete
~5 minutes for full workflow

---

## 2. Client Demo Collection
**File:** `client-demo/Client-Demo.postman_collection.json`

### Purpose
Demonstrates SDK integration with a real client application (Order Service).

### What's Included
- ✅ Health check endpoints
- ✅ Order creation with various scenarios
- ✅ Test scripts with assertions
- ✅ Multiple order types (basic, large, single item, minimal)

### Best For
- Testing SDK integration
- Validating generated SDKs
- Real-world application examples
- CI/CD testing

### Test Scenarios
| Scenario | Description | Items | Value |
|----------|-------------|-------|-------|
| Basic Order | Standard 2-item order | 2 | $109.97 |
| Large Order | Tech equipment bundle | 4 | $2,219.95 |
| Single Item | One product type | 1 | $59.97 |
| Minimal | Quick test order | 1 | $9.99 |

### Time to Complete
~2 minutes (requires client-demo app running on port 8081)

---

## 3. Advanced Events Demo Collection ⭐ NEW
**File:** `Advanced-Events-Demo.postman_collection.json`

### Purpose
Comprehensive collection showcasing **13 different event types** across **4 business domains**.

### What's Included
- ✅ **4 Complete Projects** (Inventory, Shipping, Notifications, Analytics)
- ✅ **13 Event Types** with detailed schemas
- ✅ **Multiple SDK Generations** (Producer & Consumer)
- ✅ **Verification Suite** for testing
- ✅ **Real-world Use Cases** and examples

### Best For
- Exploring different event types
- Multi-domain architectures
- Advanced event patterns
- Production-ready schemas
- Learning event-driven design

### Business Domains

#### 🏪 Inventory Management
| Event | Description | Fanout | Schema |
|-------|-------------|--------|--------|
| inventory.stock.updated | Stock level changes | No | ✅ v1.0.0 |
| inventory.low.stock.alert | Low stock warnings | Yes | - |
| inventory.product.restocked | Restock notifications | No | - |

**Use Cases:** Warehouse management, auto-reordering, inventory tracking

---

#### 🚚 Shipping & Logistics
| Event | Description | Fanout | Schema |
|-------|-------------|--------|--------|
| shipping.shipment.created | New shipment | No | ✅ v1.0.0 |
| shipping.delivery.status.updated | Tracking updates | Yes | - |
| shipping.package.delivered | Delivery confirmation | Yes | - |

**Use Cases:** Package tracking, delivery notifications, logistics analytics

---

#### 📢 Notification Service
| Event | Description | Fanout | Schema |
|-------|-------------|--------|--------|
| notification.email.sent | Email sent | No | ✅ v1.0.0 |
| notification.sms.sent | SMS sent | No | - |
| notification.push.sent | Push notification | Yes | - |

**Use Cases:** Multi-channel notifications, delivery tracking, campaign analytics

---

#### 📊 Analytics Platform
| Event | Description | Fanout | Schema |
|-------|-------------|--------|--------|
| analytics.user.activity | User actions | No | ✅ v1.0.0 |
| analytics.product.viewed | Product views | Yes | - |
| analytics.conversion.completed | Conversions | Yes | - |

**Use Cases:** User behavior analysis, funnel tracking, A/B testing, personalization

### Time to Complete
~5-10 minutes for complete setup (all domains)

---

## 📊 Quick Comparison

| Feature | Event Registry | Client Demo | Advanced Events |
|---------|---------------|-------------|-----------------|
| **Projects** | 2 | 0 (uses existing) | 4 |
| **Events** | 3 | 1 (consumption) | 13 |
| **Domains** | E-commerce | Orders only | Multi-domain |
| **Schemas** | 2 detailed | N/A | 4 detailed |
| **SDK Generation** | Yes (2) | No | Yes (4) |
| **Complexity** | Beginner | Intermediate | Advanced |
| **Purpose** | Learn basics | Test integration | Production patterns |

---

## 🚀 Quick Start Guide

### For Beginners
**Start with:** Event Registry Service Collection

1. Import `Event-Registry-Service.postman_collection.json`
2. Run **"1. Projects"** folder
3. Run **"2. Events"** folder
4. Run **"3. Event Versions"** folder
5. Run **"4. SDK Generation"** folder

**Time:** 5 minutes | **Learning:** Core concepts

---

### For Integration Testing
**Start with:** Client Demo Collection

**Prerequisites:**
1. Complete Event Registry Collection first
2. Start client-demo app: `cd client-demo && ./gradlew bootRun`

**Then:**
1. Import `client-demo/Client-Demo.postman_collection.json`
2. Update `clientBaseUrl` to `http://localhost:8081`
3. Run all order creation scenarios

**Time:** 2 minutes | **Learning:** SDK usage in real apps

---

### For Production Planning
**Start with:** Advanced Events Demo Collection

1. Import `Advanced-Events-Demo.postman_collection.json`
2. Follow **[ADVANCED_EVENTS_QUICKSTART.md](./ADVANCED_EVENTS_QUICKSTART.md)**
3. Execute Phase 1-4 in order

**Time:** 5-10 minutes | **Learning:** Real-world event patterns

---

## 📁 File Locations

```
freemarker-demo/
├── Event-Registry-Service.postman_collection.json     # Main collection
├── Advanced-Events-Demo.postman_collection.json       # Advanced collection ⭐
├── ADVANCED_EVENTS_GUIDE.md                           # Detailed guide
├── ADVANCED_EVENTS_QUICKSTART.md                      # Quick reference
├── COLLECTIONS_SUMMARY.md                             # This file
└── client-demo/
    └── Client-Demo.postman_collection.json            # Client integration
```

---

## 🎯 Use Case Matrix

| Your Goal | Recommended Collection | Time |
|-----------|----------------------|------|
| Learn the basics | Event Registry Service | 5 min |
| Test SDK integration | Client Demo | 2 min |
| Explore event types | Advanced Events Demo | 10 min |
| Design inventory system | Advanced Events (Inventory) | 3 min |
| Build tracking system | Advanced Events (Shipping) | 3 min |
| Multi-channel notifications | Advanced Events (Notifications) | 3 min |
| User analytics | Advanced Events (Analytics) | 3 min |
| All of the above | All collections | 15 min |

---

## 🛠️ How to Import

### Method 1: Import File
1. Open Postman
2. Click **Import** button (top left)
3. Click **Upload Files**
4. Select the `.json` file
5. Click **Import**

### Method 2: Drag & Drop
1. Open Postman
2. Drag the `.json` file from your file explorer
3. Drop it onto the Postman window
4. Collection imported!

### Method 3: Import from URL (if hosted)
1. Click **Import** → **Link**
2. Paste the URL to the collection
3. Click **Continue** → **Import**

---

## ⚙️ Configuration

### Base URLs
Each collection uses these default URLs:

| Collection | Variable | Default Value |
|------------|----------|---------------|
| Event Registry Service | `{{baseUrl}}` | `http://localhost:8080` |
| Client Demo | `{{clientBaseUrl}}` | `http://localhost:8081` |
| Advanced Events Demo | `{{baseUrl}}` | `http://localhost:8080` |

### Update URLs
1. Click on collection name
2. Go to **Variables** tab
3. Update the `Current value`
4. Save

---

## 🔄 Workflow Recommendations

### Complete Learning Path
```
1. Event Registry Service (Basics)
   ↓
2. Advanced Events Demo (Patterns)
   ↓
3. Client Demo (Integration)
   ↓
4. Build your own application!
```

### Quick Demo Path
```
1. Advanced Events Demo → Pick one domain
   ↓
2. Generate SDKs
   ↓
3. Show generated code
```

### CI/CD Testing Path
```
1. Event Registry Service → Setup infrastructure
   ↓
2. Advanced Events Demo → Register all events
   ↓
3. Client Demo → Integration tests
   ↓
4. Newman CLI → Automated runs
```

---

## 🧪 Running with Newman (CLI)

### Install Newman
```bash
npm install -g newman
```

### Run Complete Collection
```bash
# Event Registry Service
newman run Event-Registry-Service.postman_collection.json

# Advanced Events Demo
newman run Advanced-Events-Demo.postman_collection.json

# Client Demo (requires running app)
newman run client-demo/Client-Demo.postman_collection.json
```

### Run with Environment
```bash
newman run Advanced-Events-Demo.postman_collection.json \
  --environment production.postman_environment.json \
  --reporters cli,json,html
```

### Run Single Folder
```bash
newman run Advanced-Events-Demo.postman_collection.json \
  --folder "Inventory Events"
```

---

## 📊 Variables Reference

### Automatically Set Variables

These variables are automatically captured by test scripts:

| Variable | Set By | Used In |
|----------|--------|---------|
| `projectId` | Create Project | All subsequent requests |
| `eventId` | Register Event | Version, SDK generation |
| `sdkId` | Generate SDK | SDK info retrieval |
| `inventoryProjectId` | Create Inventory Project | Inventory events |
| `shippingProjectId` | Create Shipping Project | Shipping events |
| `notificationProjectId` | Create Notification Project | Notification events |
| `analyticsProjectId` | Create Analytics Project | Analytics events |

### Manual Variables

Set these based on your environment:

| Variable | Purpose | Example |
|----------|---------|---------|
| `baseUrl` | Service endpoint | `http://localhost:8080` |
| `clientBaseUrl` | Client app endpoint | `http://localhost:8081` |

---

## 📚 Related Documentation

| Document | Purpose | Audience |
|----------|---------|----------|
| **[QUICKSTART.md](./QUICKSTART.md)** | Get started quickly | Beginners |
| **[API_EXAMPLES.md](./API_EXAMPLES.md)** | API reference | Developers |
| **[POSTMAN_GUIDE.md](./POSTMAN_GUIDE.md)** | Postman usage | All |
| **[SDK_USAGE_GUIDE.md](./SDK_USAGE_GUIDE.md)** | SDK integration | Developers |
| **[ADVANCED_EVENTS_GUIDE.md](./ADVANCED_EVENTS_GUIDE.md)** | Advanced patterns | Advanced |
| **[ADVANCED_EVENTS_QUICKSTART.md](./ADVANCED_EVENTS_QUICKSTART.md)** | Quick reference | All |

---

## 🎨 Event Type Catalog

All events across all collections:

### E-commerce & Orders
- ✅ order.created
- ✅ payment.processed

### User Management
- ✅ user.registered

### Inventory & Stock
- ✅ inventory.stock.updated ⭐
- ✅ inventory.low.stock.alert ⭐
- ✅ inventory.product.restocked ⭐

### Shipping & Logistics
- ✅ shipping.shipment.created ⭐
- ✅ shipping.delivery.status.updated ⭐
- ✅ shipping.package.delivered ⭐

### Notifications
- ✅ notification.email.sent ⭐
- ✅ notification.sms.sent ⭐
- ✅ notification.push.sent ⭐

### Analytics
- ✅ analytics.user.activity ⭐
- ✅ analytics.product.viewed ⭐
- ✅ analytics.conversion.completed ⭐

**⭐ New in Advanced Events Demo**

---

## 💡 Pro Tips

### Tip 1: Use Collection Runner
Run entire workflows automatically:
1. Right-click collection
2. Select **Run collection**
3. Choose folders to run
4. Set iterations and delays
5. Click **Run**

### Tip 2: Create Environments
Separate configs for different stages:
- Local Development
- Staging
- Production

### Tip 3: Share Collections
Export and share with your team:
1. Right-click collection
2. Select **Export**
3. Choose format (v2.1 recommended)
4. Share the `.json` file

### Tip 4: Fork Collections
Keep your customizations:
1. Right-click collection
2. Select **Create a fork**
3. Make your changes
4. Merge back if needed

### Tip 5: Monitor in Postman Cloud
Set up monitors to run collections periodically:
1. Click collection **...** menu
2. Select **Monitor collection**
3. Configure schedule
4. Get alerts on failures

---

## 🆘 Troubleshooting

### Issue: Variables not saving
**Solution:** Check test scripts are executing. Enable Postman Console (**View → Show Postman Console**).

### Issue: Requests failing with 404
**Solution:** Ensure service is running and `baseUrl` is correct.

### Issue: SDK generation fails
**Solution:** Make sure events have schemas added before generating SDKs.

### Issue: Cannot find generated SDKs
**Solution:** Check `generated-sdks/` folder in project root. Path is shown in response.

---

## 🚀 Next Steps

1. ✅ **Import** all three collections
2. ✅ **Start** with Event Registry Service collection
3. ✅ **Explore** Advanced Events Demo for your domain
4. ✅ **Test** integration with Client Demo
5. ✅ **Build** your own event-driven application!

---

## 📞 Support

- **Documentation:** See `docs/` folder
- **Issues:** Check existing Postman requests and responses
- **Logs:** Review service logs for detailed errors
- **Schema Validation:** Use https://www.jsonschemavalidator.net/

---

**Happy Testing! 🎉**

*Collections designed and tested for Event Registry Service v1.0*

