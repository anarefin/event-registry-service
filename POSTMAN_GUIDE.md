# Postman Collection Guide - Event Registry Service

## 📦 Import Instructions

1. Open Postman
2. Click **Import** button in the top left
3. Select the file: `Event-Registry-Service.postman_collection.json`
4. The collection will be imported with all requests organized in folders

## 🚀 Quick Start Workflow

Follow this sequence to test the complete flow:

### Step 1: Create a Project
```
POST {{baseUrl}}/api/projects
```
Run: **"Create Project - E-Commerce"**

The `projectId` will be automatically saved to collection variables.

### Step 2: Register Events
```
POST {{baseUrl}}/api/projects/{{projectId}}/events
```
Run these in sequence:
- **"Register Event - Order Created"** (saves eventId)
- **"Register Event - User Registered"**
- **"Register Event - Payment Processed"**

### Step 3: Add Event Versions with Schemas
```
POST {{baseUrl}}/api/events/{{eventId}}/versions
```
Run:
- **"Add Event Version - Order Created v1.0.0"**
- **"Add Event Version - User Registered v1.0.0"**

### Step 4: Generate SDKs
```
POST {{baseUrl}}/api/projects/{{projectId}}/generate-sdk
```
Run:
- **"Generate Producer SDK"** - Creates SDK for publishing events
- **"Generate Consumer SDK"** - Creates SDK for consuming events

### Step 5: Verify Results
Run these GET requests to verify:
- **"Get All Projects"**
- **"Get Events by Project"**
- **"Get SDKs by Project"**

## 📋 Collection Structure

### 1. Projects Folder
- **Create Project - E-Commerce**: Creates an e-commerce project
- **Create Project - User Service**: Creates a user service project
- **Get All Projects**: Lists all registered projects
- **Get Project by ID**: Retrieves specific project details

### 2. Events Folder
- **Register Event - Order Created**: Registers order creation event
- **Register Event - User Registered**: Registers user registration event
- **Register Event - Payment Processed**: Registers payment event (with fanout)
- **Get Events by Project**: Lists all events for a project
- **Get Event by ID**: Gets specific event details

### 3. Event Versions Folder
- **Add Event Version - Order Created v1.0.0**: Adds JSON schema for order events
- **Add Event Version - User Registered v1.0.0**: Adds JSON schema for user events
- **Get All Event Versions**: Lists all versions for an event
- **Get Specific Event Version**: Gets a specific version schema

### 4. SDK Generation Folder
- **Generate Producer SDK**: Creates SDK for event publishing
- **Generate Consumer SDK**: Creates SDK for event consumption
- **Generate Consumer SDK - Multiple Events**: Consumer SDK with multiple events
- **Get SDKs by Project**: Lists all generated SDKs
- **Get SDK Info by ID**: Gets SDK generation details

### 5. Health & Monitoring Folder
- **Health Check**: Verifies application is running

## 🔧 Collection Variables

The collection uses these variables (automatically managed):

| Variable | Description | Auto-Set |
|----------|-------------|----------|
| `baseUrl` | API base URL (default: http://localhost:8080) | No |
| `projectId` | Current project UUID | Yes |
| `eventId` | Current event UUID | Yes |

### How Auto-Set Works

The collection includes **Test Scripts** that automatically capture and save IDs:

```javascript
// Example: After creating a project
if (pm.response.code === 201) {
    const response = pm.response.json();
    pm.collectionVariables.set('projectId', response.id);
}
```

## 📝 Sample Requests & Responses

### Create Project Request
```json
{
  "name": "ecommerce-platform",
  "groupId": "com.example.ecommerce",
  "description": "E-commerce platform event management system"
}
```

### Expected Response (201 Created)
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "name": "ecommerce-platform",
  "groupId": "com.example.ecommerce",
  "description": "E-commerce platform event management system",
  "createdAt": "2024-11-19T10:00:00Z"
}
```

### Register Event Request
```json
{
  "name": "order.created",
  "exchange": "ecommerce.orders",
  "routingKey": "order.created",
  "fanoutEnabled": false
}
```

### Generate SDK Request
```json
{
  "sdkType": "PRODUCER",
  "version": "1.0.0",
  "eventNames": ["order.created", "payment.processed"]
}
```

## 🎯 Testing Scenarios

### Scenario 1: Complete E-Commerce Setup
1. Create "ecommerce-platform" project
2. Register events: order.created, payment.processed, inventory.updated
3. Add schemas for each event (v1.0.0)
4. Generate Producer SDK
5. Generate Consumer SDK

### Scenario 2: Multi-Service Architecture
1. Create multiple projects (orders, users, payments)
2. Register events in each project
3. Add event versions with schemas
4. Generate SDKs for each service

### Scenario 3: Event Schema Evolution
1. Create project and register event
2. Add version 1.0.0 schema
3. Add version 1.1.0 schema (with additional fields)
4. Generate SDKs for different versions

## 🛠️ Customization

### Change Base URL
If running on a different port or host:
1. Click on the collection name
2. Go to **Variables** tab
3. Update `baseUrl` value
4. Save changes

### Manual Variable Setting
If auto-capture doesn't work:
1. Run the create/register request
2. Copy the `id` from the response
3. Go to Collection Variables
4. Paste the ID into `projectId` or `eventId`
5. Save

## 🔍 Troubleshooting

### 404 Not Found
- Ensure the service is running: `docker compose ps`
- Check if `projectId` or `eventId` variables are set
- Verify the endpoint path is correct

### 400 Bad Request
- Check request body format (valid JSON)
- Ensure required fields are present
- Validate schema format for event versions

### 500 Internal Server Error
- Check application logs: `docker compose logs app`
- Verify database connection
- Ensure event names match registered events (for SDK generation)

## 📚 Additional Resources

- **API Documentation**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health
- **Application Logs**: `docker compose logs -f app`
- **Database Access**: `docker compose exec postgres psql -U eventregistry -d eventregistry_db`

## 💡 Pro Tips

1. **Run in Sequence**: Execute requests in order within each folder for best results
2. **Check Responses**: Review response bodies to understand data structure
3. **Save Examples**: Use Postman's "Save Response" feature for reference
4. **Use Environments**: Create Postman environments for dev/staging/prod
5. **Test Scripts**: Leverage the pre-configured test scripts for automation

## 🎓 Learning Path

**Beginner Flow:**
1. Create one project
2. Register one event
3. Add one event version
4. Generate one SDK

**Intermediate Flow:**
1. Create multiple projects
2. Register multiple events per project
3. Add multiple versions per event
4. Generate both Producer and Consumer SDKs

**Advanced Flow:**
1. Set up complete microservices architecture
2. Implement event versioning strategy
3. Generate and integrate SDKs into applications
4. Monitor SDK generation history

---

**Happy Testing! 🚀**

For issues or questions, check the application logs or refer to the main README.md


