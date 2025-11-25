# Quick Start Guide

Get the client demo up and running in minutes!

## Prerequisites Check

```bash
# Check Java version (need 21+)
java -version

# Check Gradle (need 8.x+)
gradle -version

# Check RabbitMQ is running
docker ps | grep rabbitmq
```

## Fast Setup (5 Steps)

### 1. Start RabbitMQ (if not running)

```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

### 2. Generate SDKs

Run from the main project directory (one level up):

```bash
cd ..
./gradlew bootRun
```

In another terminal, generate SDKs using the provided scripts or manually via API calls (see full README.md).

### 3. Update Dependencies

Edit `build.gradle` and add the generated SDK coordinates:

```gradle
implementation 'com.eventregistry.sdk:your-project-producer-sdk:1.0.0'
implementation 'com.eventregistry.sdk:your-project-consumer-sdk:1.0.0'
```

### 4. Configure SDK Integration

Uncomment the code blocks in:
- `config/SdkConfiguration.java`
- `service/OrderService.java`
- `listener/OrderEventListener.java`
- `service/ConsumerService.java`

Update the import statements with your actual SDK package names.

### 5. Run the Application

```bash
./gradlew bootRun
```

The app starts on port 8081.

## Test It!

### Option 1: Using curl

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

### Option 2: Using sample-requests.http

Open `sample-requests.http` in VS Code or IntelliJ and click "Send Request" on any example.

## Verify

Check the logs - you should see:
1. ✅ Order creation request received
2. ✅ Event published
3. ✅ Event received by consumer
4. ✅ Event processed successfully

## Troubleshooting

**Can't connect to RabbitMQ?**
```bash
# Check if running
docker ps | grep rabbitmq

# Check logs
docker logs rabbitmq
```

**SDK not found?**
```bash
# Check Maven Local
ls ~/.m2/repository/com/eventregistry/sdk/

# Regenerate SDK if needed
```

**Port 8081 already in use?**
Change in `src/main/resources/application.yml`:
```yaml
server:
  port: 8082  # or any available port
```

## Next Steps

Read the full [README.md](README.md) for:
- Detailed architecture
- Configuration options
- Advanced features
- Production considerations

Happy coding! 🚀

