# Event Registry Service - API Examples

Quick reference guide with curl commands for testing the API directly.

## 🚀 Quick Test Commands

### 1️⃣ Create a Project

```bash
curl -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "ecommerce-platform",
    "groupId": "com.example.ecommerce",
    "description": "E-commerce platform event management"
  }'
```

**Response:**
```json
{
  "id": "e88e1789-e5fa-4159-8a24-6afb6af30f25",
  "name": "ecommerce-platform",
  "groupId": "com.example.ecommerce",
  "description": "E-commerce platform event management",
  "createdAt": "2024-11-19T10:00:00Z"
}
```

### 2️⃣ Get All Projects

```bash
curl http://localhost:8080/api/projects
```

### 3️⃣ Register an Event

```bash
# Replace {PROJECT_ID} with actual project ID
curl -X POST http://localhost:8080/api/projects/{PROJECT_ID}/events \
  -H "Content-Type: application/json" \
  -d '{
    "name": "order.created",
    "exchange": "ecommerce.orders",
    "routingKey": "order.created",
    "fanoutEnabled": false
  }'
```

**Example with actual ID:**
```bash
export PROJECT_ID="e88e1789-e5fa-4159-8a24-6afb6af30f25"

curl -X POST http://localhost:8080/api/projects/$PROJECT_ID/events \
  -H "Content-Type: application/json" \
  -d '{
    "name": "order.created",
    "exchange": "ecommerce.orders",
    "routingKey": "order.created",
    "fanoutEnabled": false
  }'
```

### 4️⃣ Add Event Version with Schema

```bash
# Replace {EVENT_ID} with actual event ID
export EVENT_ID="your-event-id-here"

curl -X POST http://localhost:8080/api/events/$EVENT_ID/versions \
  -H "Content-Type: application/json" \
  -d '{
    "version": "1.0.0",
    "schema": {
      "$schema": "http://json-schema.org/draft-07/schema#",
      "type": "object",
      "title": "OrderCreated",
      "description": "Event emitted when a new order is created",
      "properties": {
        "orderId": {
          "type": "string",
          "description": "Unique order identifier"
        },
        "customerId": {
          "type": "string",
          "description": "Customer identifier"
        },
        "orderDate": {
          "type": "string",
          "format": "date-time",
          "description": "Order creation timestamp"
        },
        "status": {
          "type": "string",
          "enum": ["PENDING", "CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"]
        },
        "totalAmount": {
          "type": "number",
          "description": "Total order amount"
        }
      },
      "required": ["orderId", "customerId", "orderDate", "status", "totalAmount"]
    }
  }'
```

### 5️⃣ Generate Producer SDK

```bash
curl -X POST http://localhost:8080/api/projects/$PROJECT_ID/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "PRODUCER",
    "version": "1.0.0",
    "eventNames": ["order.created"]
  }'
```

### 6️⃣ Generate Consumer SDK

```bash
curl -X POST http://localhost:8080/api/projects/$PROJECT_ID/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{
    "sdkType": "CONSUMER",
    "version": "1.0.0",
    "eventNames": ["order.created"]
  }'
```

### 7️⃣ Get SDKs for a Project

```bash
curl http://localhost:8080/api/projects/$PROJECT_ID/sdks
```

### 8️⃣ Health Check

```bash
curl http://localhost:8080/actuator/health
```

## 🔄 Complete Workflow Script

Save this as `test-api.sh` and run it:

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"

echo "🚀 Testing Event Registry Service API"
echo "======================================"

# 1. Create Project
echo -e "\n1️⃣  Creating project..."
PROJECT_RESPONSE=$(curl -s -X POST $BASE_URL/api/projects \
  -H "Content-Type: application/json" \
  -d '{
    "name": "test-project",
    "groupId": "com.test",
    "description": "Test project"
  }')

PROJECT_ID=$(echo $PROJECT_RESPONSE | jq -r '.id')
echo "✅ Project created: $PROJECT_ID"

# 2. Register Event
echo -e "\n2️⃣  Registering event..."
EVENT_RESPONSE=$(curl -s -X POST $BASE_URL/api/projects/$PROJECT_ID/events \
  -H "Content-Type: application/json" \
  -d '{
    "name": "test.event",
    "exchange": "test.exchange",
    "routingKey": "test.event",
    "fanoutEnabled": false
  }')

EVENT_ID=$(echo $EVENT_RESPONSE | jq -r '.id')
echo "✅ Event registered: $EVENT_ID"

# 3. Add Event Version
echo -e "\n3️⃣  Adding event version..."
curl -s -X POST $BASE_URL/api/events/$EVENT_ID/versions \
  -H "Content-Type: application/json" \
  -d '{
    "version": "1.0.0",
    "schema": {
      "$schema": "http://json-schema.org/draft-07/schema#",
      "type": "object",
      "properties": {
        "id": {"type": "string"},
        "message": {"type": "string"}
      },
      "required": ["id"]
    }
  }' > /dev/null

echo "✅ Event version added"

# 4. Generate Producer SDK
echo -e "\n4️⃣  Generating Producer SDK..."
PRODUCER_SDK=$(curl -s -X POST $BASE_URL/api/projects/$PROJECT_ID/generate-sdk \
  -H "Content-Type: application/json" \
  -d "{
    \"sdkType\": \"PRODUCER\",
    \"version\": \"1.0.0\",
    \"eventNames\": [\"test.event\"]
  }")

echo "✅ Producer SDK generated"
echo $PRODUCER_SDK | jq '.'

# 5. Generate Consumer SDK
echo -e "\n5️⃣  Generating Consumer SDK..."
CONSUMER_SDK=$(curl -s -X POST $BASE_URL/api/projects/$PROJECT_ID/generate-sdk \
  -H "Content-Type: application/json" \
  -d "{
    \"sdkType\": \"CONSUMER\",
    \"version\": \"1.0.0\",
    \"eventNames\": [\"test.event\"]
  }")

echo "✅ Consumer SDK generated"
echo $CONSUMER_SDK | jq '.'

# 6. Get all SDKs
echo -e "\n6️⃣  Getting all SDKs..."
curl -s $BASE_URL/api/projects/$PROJECT_ID/sdks | jq '.'

echo -e "\n✨ Test complete!"
echo "======================================"
echo "Project ID: $PROJECT_ID"
echo "Event ID: $EVENT_ID"
```

Make it executable and run:
```bash
chmod +x test-api.sh
./test-api.sh
```

## 📊 Response Examples

### Project Response
```json
{
  "id": "e88e1789-e5fa-4159-8a24-6afb6af30f25",
  "name": "ecommerce-platform",
  "groupId": "com.example.ecommerce",
  "description": "E-commerce platform event management",
  "createdAt": "2024-11-19T10:00:00Z"
}
```

### Event Response
```json
{
  "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "name": "order.created",
  "exchange": "ecommerce.orders",
  "routingKey": "order.created",
  "fanoutEnabled": false,
  "projectId": "e88e1789-e5fa-4159-8a24-6afb6af30f25",
  "createdAt": "2024-11-19T10:01:00Z"
}
```

### SDK Generation Response
```json
{
  "id": "sdk-12345",
  "projectId": "e88e1789-e5fa-4159-8a24-6afb6af30f25",
  "sdkType": "PRODUCER",
  "version": "1.0.0",
  "status": "SUCCESS",
  "mavenCoordinates": "com.example.ecommerce:ecommerce-platform-producer:1.0.0",
  "sdkPath": "/app/generated-sdks/...",
  "generatedAt": "2024-11-19T10:02:00Z"
}
```

## 🔍 Testing Tips

### Using jq for Pretty JSON
```bash
curl http://localhost:8080/api/projects | jq .
```

### Save Project ID as Variable
```bash
PROJECT_ID=$(curl -s -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{"name":"test","groupId":"com.test","description":"Test"}' \
  | jq -r '.id')

echo $PROJECT_ID
```

### Check Application Logs
```bash
docker compose logs -f app
```

### Access Database
```bash
docker compose exec postgres psql -U eventregistry -d eventregistry_db

# List projects
SELECT id, name, group_id FROM projects;

# List events
SELECT id, name, project_id FROM events;
```

## 🐛 Troubleshooting

### Connection Refused
```bash
# Check if services are running
docker compose ps

# Restart if needed
docker compose restart app
```

### Invalid JSON
```bash
# Validate JSON before sending
echo '{"name":"test"}' | jq .
```

### View Response Headers
```bash
curl -i http://localhost:8080/api/projects
```

### Debug Request
```bash
curl -v -X POST http://localhost:8080/api/projects \
  -H "Content-Type: application/json" \
  -d '{"name":"test","groupId":"com.test","description":"Test"}'
```

---

**💡 Pro Tip:** Use the Postman collection for a better testing experience with automatic variable management!


