# 🧪 Testing Guide - Event Registry Service

## 📚 Documentation Files

You now have complete testing documentation:

| File | Purpose | Best For |
|------|---------|----------|
| `Event-Registry-Service.postman_collection.json` | Complete Postman collection | GUI testing with Postman |
| `POSTMAN_GUIDE.md` | Detailed Postman usage guide | Learning the API flow |
| `API_EXAMPLES.md` | curl command examples | Command-line testing |

## 🚀 Quick Start Options

### Option 1: Postman (Recommended for Beginners)

1. **Import Collection**
   ```
   Open Postman → Import → Select Event-Registry-Service.postman_collection.json
   ```

2. **Run Requests in Order**
   - 📁 1. Projects → Create Project - E-Commerce
   - 📁 2. Events → Register Event - Order Created
   - 📁 3. Event Versions → Add Event Version - Order Created v1.0.0
   - 📁 4. SDK Generation → Generate Producer SDK

3. **Read the Guide**
   - Open `POSTMAN_GUIDE.md` for detailed instructions
   - Variables are automatically set!

### Option 2: Command Line (For Advanced Users)

**Quick Test:**
```bash
# 1. Create project
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{"name":"test-project","groupId":"com.test","description":"Test"}'

# 2. Check health
curl http://localhost:8080/actuator/health
```

**Full Test Script:**
```bash
# See API_EXAMPLES.md for complete workflow script
./test-api.sh
```

## 📋 What's in the Postman Collection?

### **25 Pre-configured Requests** organized in 5 folders:

#### 1️⃣ Projects (4 requests)
- ✅ Create Project - E-Commerce
- ✅ Create Project - User Service  
- ✅ Get All Projects
- ✅ Get Project by ID

#### 2️⃣ Events (5 requests)
- ✅ Register Event - Order Created
- ✅ Register Event - User Registered
- ✅ Register Event - Payment Processed
- ✅ Get Events by Project
- ✅ Get Event by ID

#### 3️⃣ Event Versions (4 requests)
- ✅ Add Event Version - Order Created v1.0.0
- ✅ Add Event Version - User Registered v1.0.0
- ✅ Get All Event Versions
- ✅ Get Specific Event Version

#### 4️⃣ SDK Generation (5 requests)
- ✅ Generate Producer SDK
- ✅ Generate Consumer SDK
- ✅ Generate Consumer SDK - Multiple Events
- ✅ Get SDKs by Project
- ✅ Get SDK Info by ID

#### 5️⃣ Health & Monitoring (1 request)
- ✅ Health Check

## 🎯 Testing Scenarios Included

### Scenario 1: E-Commerce Platform
```
Project: ecommerce-platform
Events: order.created, payment.processed
Schema: Complete order schema with items, shipping
SDKs: Producer + Consumer
```

### Scenario 2: User Management
```
Project: user-service
Events: user.registered
Schema: User profile with preferences
SDKs: Producer + Consumer
```

### Scenario 3: Multiple Events
```
Project: Any
Events: Multiple events in one SDK
Schema: Multiple schemas with different versions
SDKs: Consumer with multiple event handlers
```

## 🔄 Typical Workflow

```mermaid
graph TD
    A[Create Project] --> B[Register Events]
    B --> C[Add Event Schemas]
    C --> D[Generate Producer SDK]
    C --> E[Generate Consumer SDK]
    D --> F[Use SDK in Application]
    E --> F
```

1. **Create Project** → Get `projectId`
2. **Register Events** → Get `eventId` for each
3. **Add Schemas** → Define event structure
4. **Generate SDKs** → Get Maven coordinates
5. **Integrate** → Use SDKs in your apps

## 📊 Sample Data Included

### Real JSON Schemas
- ✅ Order Created Event (with items, shipping address)
- ✅ User Registered Event (with profile, preferences)
- ✅ Payment Processed Event

### Realistic Examples
- ✅ E-commerce platform setup
- ✅ Microservices architecture
- ✅ Event versioning strategies

## 🛠️ Features

### Automatic Variable Management
```javascript
// After creating a project
projectId = auto-captured ✅
// After registering an event
eventId = auto-captured ✅
```

### Pre-configured Test Scripts
- Auto-save important IDs
- Validation checks
- Console logging

### Complete Documentation
- Request descriptions
- Example responses
- Troubleshooting tips

## 🎓 Learning Resources

### For Beginners
1. Start with `POSTMAN_GUIDE.md`
2. Import collection in Postman
3. Follow "Quick Start Workflow"
4. Run requests one by one

### For Advanced Users
1. Check `API_EXAMPLES.md`
2. Use curl commands
3. Create automation scripts
4. Integrate with CI/CD

### For Integration
1. Generate SDKs via API
2. Get Maven coordinates
3. Add to your project's pom.xml/build.gradle
4. Use generated classes

## 📝 Quick Reference

### Base URL
```
http://localhost:8080
```

### Main Endpoints
```
POST   /api/projects                           # Create project
GET    /api/projects                           # List projects
POST   /api/projects/{id}/events               # Register event
POST   /api/events/{id}/versions               # Add version
POST   /api/projects/{id}/generate-sdk         # Generate SDK
GET    /api/projects/{id}/sdks                 # List SDKs
```

### Health Check
```
GET    /actuator/health                        # Check status
```

## 🐛 Troubleshooting

### Issue: Variables not set
**Solution:** Run create requests first, they auto-save IDs

### Issue: 404 Not Found
**Solution:** Check if projectId/eventId variables exist

### Issue: Service not responding
**Solution:** 
```bash
docker compose ps           # Check if running
docker compose logs app     # Check logs
docker compose restart app  # Restart if needed
```

## 🎉 What You Can Do Now

✅ Test all API endpoints with Postman  
✅ Automate testing with curl scripts  
✅ Create projects and events  
✅ Define event schemas  
✅ Generate Producer SDKs  
✅ Generate Consumer SDKs  
✅ Monitor SDK generation  
✅ Integrate with your applications  

## 📞 Next Steps

1. **Import the Postman collection**
2. **Read POSTMAN_GUIDE.md**
3. **Run the Quick Start Workflow**
4. **Explore all endpoints**
5. **Generate your first SDK!**

---

**Happy Testing! 🚀**

Need help? Check:
- `POSTMAN_GUIDE.md` - Detailed Postman usage
- `API_EXAMPLES.md` - curl command examples  
- `README.md` - Project overview
- Application logs: `docker compose logs app`


