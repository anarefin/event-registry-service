# Docker Deployment - Complete Setup

## 🐳 What Was Added

1. **Dockerfile** - Multi-stage build for the Spring Boot application
2. **docker-compose.yml** - Orchestrates PostgreSQL and the application
3. **docker-start.sh** - Automated startup script with health checks
4. **.dockerignore** - Optimizes Docker build
5. **DOCKER.md** - Comprehensive Docker documentation

## 🚀 Quick Start

### Using the Start Script (Easiest)

```bash
./docker-start.sh
```

This script will:
- Check Docker installation
- Build the application
- Start PostgreSQL and the application
- Wait for services to be healthy
- Show you access URLs

### Manual Start

```bash
# Start services
docker-compose up -d

# View logs
docker-compose logs -f

# Check status
docker-compose ps

# Stop services
docker-compose down
```

## 📦 Docker Services

### PostgreSQL Container
- **Image**: postgres:17-alpine
- **Port**: 5432
- **Database**: eventregistry
- **User/Pass**: postgres/postgres
- **Volume**: postgres_data (persistent)

### Application Container
- **Built from**: Dockerfile (multi-stage)
- **Port**: 8080
- **Base Image**: eclipse-temurin:21-jre
- **Includes**: Gradle 8.11 (for SDK generation)
- **Volumes**:
  - generated_sdks (SDK output)
  - ~/.m2 (Maven local, mounted from host)

## 🌐 Access Points

Once running:

| Service | URL |
|---------|-----|
| Application | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Health Check | http://localhost:8080/actuator/health |
| PostgreSQL | localhost:5432 |

## 📂 Docker Volumes

### Volume Mapping

```
Host Machine                Docker Container
───────────────────────────────────────────────
~/.m2/                 →    /root/.m2/
(Your Maven repo)           (Container Maven repo)

Docker Volume              Container Mount
───────────────────────────────────────────────
postgres_data          →    /var/lib/postgresql/data
generated_sdks         →    /app/generated-sdks
```

### Why Mount ~/.m2?

Generated SDKs are published to Maven local repository. By mounting your host's `~/.m2` directory, the generated SDKs are immediately available to other projects on your host machine!

## 🔧 Docker Architecture

```
┌────────────────────────────────────────────────────────────┐
│                     Docker Host Machine                     │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │            Docker Compose Network                     │  │
│  │                                                        │  │
│  │  ┌─────────────────┐      ┌────────────────────┐    │  │
│  │  │   PostgreSQL    │      │   Spring Boot App  │    │  │
│  │  │   Container     │◄─────┤   Container        │    │  │
│  │  │                 │      │                    │    │  │
│  │  │ Port: 5432      │      │ Port: 8080         │    │  │
│  │  │ Health: OK      │      │ Health: OK         │    │  │
│  │  └────────┬────────┘      └──────────┬─────────┘    │  │
│  │           │                            │              │  │
│  └───────────┼────────────────────────────┼──────────────┘  │
│              │                            │                 │
│       ┌──────▼─────┐              ┌──────▼──────┐         │
│       │ postgres_  │              │ generated_  │         │
│       │   data     │              │   sdks      │         │
│       │  (Volume)  │              │  (Volume)   │         │
│       └────────────┘              └──────┬──────┘         │
│                                           │                 │
│                                    ┌──────▼──────┐         │
│                                    │ ~/.m2/      │         │
│                                    │ (Host Mount)│         │
│                                    └─────────────┘         │
└────────────────────────────────────────────────────────────┘
```

## 🔄 Typical Workflow

### 1. Start Services

```bash
docker-compose up -d
```

### 2. Generate SDK via API

```bash
# Create project, event, version (see QUICKSTART.md)
# Then generate SDK
curl -X POST http://localhost:8080/api/projects/{projectId}/generate-sdk \
  -H "Content-Type: application/json" \
  -d '{"sdkType": "producer", "version": "1.0.0"}'
```

### 3. Use Generated SDK

The SDK is now in your `~/.m2/repository/` and can be used in any project:

```groovy
dependencies {
    implementation 'com.mycompany.events:payment-service-producer-sdk:1.0.0'
}
```

### 4. View Generated Files

```bash
# Inside container
docker-compose exec app ls -la /app/generated-sdks

# On host
ls -la ~/.m2/repository/com/mycompany/events/
```

## 📊 Common Commands

```bash
# View logs (follow)
docker-compose logs -f

# View only app logs
docker-compose logs -f app

# Check service status
docker-compose ps

# Restart a service
docker-compose restart app

# Rebuild and restart
docker-compose up -d --build

# Execute command in container
docker-compose exec app bash

# Connect to PostgreSQL
docker-compose exec postgres psql -U postgres -d eventregistry

# View database tables
docker-compose exec postgres psql -U postgres -d eventregistry -c "\dt"

# Stop services (keep data)
docker-compose stop

# Stop and remove containers (keep volumes)
docker-compose down

# Stop and remove everything including volumes (DESTRUCTIVE!)
docker-compose down -v
```

## 🐛 Troubleshooting

### Application Won't Start

```bash
# Check logs
docker-compose logs app

# Check if PostgreSQL is healthy
docker-compose ps postgres

# Restart services
docker-compose restart
```

### Port Already in Use

```bash
# Check what's using port 8080
lsof -i :8080

# Check what's using port 5432
lsof -i :5432

# Kill the process or change ports in docker-compose.yml
```

### Database Connection Failed

```bash
# Test PostgreSQL
docker-compose exec postgres pg_isready -U postgres

# View PostgreSQL logs
docker-compose logs postgres
```

### SDK Generation Fails

```bash
# Check if Gradle is available
docker-compose exec app gradle --version

# Check workspace
docker-compose exec app ls -la /app/generated-sdks

# Check Maven local
docker-compose exec app ls -la /root/.m2/repository
```

### Reset Everything

```bash
# Nuclear option - fresh start
docker-compose down -v
docker-compose up -d --build
```

## ⚙️ Configuration

### Environment Variables

Edit `docker-compose.yml` or create `.env` file:

```env
POSTGRES_PASSWORD=your-secure-password
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/eventregistry
JAVA_OPTS=-Xmx1024m -Xms512m
```

### Resource Limits

Add to `docker-compose.yml`:

```yaml
app:
  deploy:
    resources:
      limits:
        memory: 1G
        cpus: '2'
      reservations:
        memory: 512M
        cpus: '1'
```

## 🔒 Security Notes

For production:
1. Change default PostgreSQL password
2. Use Docker secrets
3. Don't expose PostgreSQL port externally
4. Enable SSL/TLS
5. Use production-grade images
6. Implement proper logging
7. Set up monitoring

## 📈 Performance Tips

1. **Increase JVM memory** if generating many SDKs:
   ```yaml
   environment:
     JAVA_OPTS: -Xmx1024m -Xms512m
   ```

2. **Use Docker volume** for faster builds:
   ```yaml
   volumes:
     - gradle-cache:/root/.gradle
   ```

3. **Limit Docker resources** to prevent system overload

## 🎯 Benefits of Docker Setup

✅ **No Local Setup Required**: No need to install JDK 21 or PostgreSQL
✅ **Consistent Environment**: Same setup on all machines
✅ **Easy Cleanup**: Remove everything with one command
✅ **Isolated**: Doesn't affect your system
✅ **Production-Ready**: Same setup for dev and prod
✅ **Fast Start**: Everything starts in seconds
✅ **Volume Persistence**: Data survives container restarts
✅ **Maven Integration**: SDKs available on host machine

## 📚 Additional Resources

- **Full Docker Guide**: [DOCKER.md](DOCKER.md)
- **Quick Start**: [QUICKSTART.md](QUICKSTART.md)
- **Full Documentation**: [README.md](README.md)
- **Implementation Details**: [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)

## 🎉 You're Ready!

Your Event Registry Service is now fully containerized and ready to use!

```bash
# Start everything
./docker-start.sh

# Open browser
open http://localhost:8080/swagger-ui.html

# Generate your first SDK! 🚀
```

