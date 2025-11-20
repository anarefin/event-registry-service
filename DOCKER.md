# Docker Deployment Guide

This guide explains how to run the Event Registry Service using Docker Compose.

## Prerequisites

- Docker Engine 20.10+
- Docker Compose 2.0+

## Quick Start

### 1. Build and Start Services

```bash
docker-compose up -d
```

This will:
- Pull PostgreSQL 17 Alpine image
- Build the Spring Boot application image
- Start PostgreSQL container
- Start the application container
- Create necessary volumes and networks

### 2. Check Status

```bash
docker-compose ps
```

Expected output:
```
NAME                     STATUS              PORTS
eventregistry-postgres   Up (healthy)        0.0.0.0:5432->5432/tcp
eventregistry-app        Up (healthy)        0.0.0.0:8080->8080/tcp
```

### 3. View Logs

```bash
# All services
docker-compose logs -f

# Application only
docker-compose logs -f app

# PostgreSQL only
docker-compose logs -f postgres
```

### 4. Access the Application

- **Application**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health

## Docker Compose Services

### PostgreSQL Service

```yaml
postgres:
  image: postgres:17-alpine
  ports: 5432:5432
  environment:
    POSTGRES_DB: eventregistry
    POSTGRES_USER: postgres
    POSTGRES_PASSWORD: postgres
```

**Features**:
- Uses PostgreSQL 17 Alpine (lightweight)
- Persistent data storage via Docker volume
- Health check enabled
- Auto-restart on failure

### Application Service

```yaml
app:
  build: ./Dockerfile
  ports: 8080:8080
  depends_on: postgres (with health check)
```

**Features**:
- Multi-stage Docker build
- Gradle for building
- JDK 21 runtime
- Gradle installed for SDK generation
- Maven local repository mounted
- Generated SDKs volume
- Health check enabled

## Docker Architecture

```
┌─────────────────────────────────────────────────┐
│                Docker Host                      │
│                                                 │
│  ┌──────────────────┐    ┌─────────────────┐  │
│  │   PostgreSQL     │    │   Application   │  │
│  │   Container      │◄───┤   Container     │  │
│  │   Port: 5432     │    │   Port: 8080    │  │
│  └──────────────────┘    └─────────────────┘  │
│         ▲                        ▲             │
│         │                        │             │
│  ┌──────┴────────┐    ┌─────────┴─────────┐  │
│  │ postgres_data │    │ generated_sdks    │  │
│  │   Volume      │    │   Volume          │  │
│  └───────────────┘    └───────────────────┘  │
│                              ▲                 │
│                              │                 │
│                       ┌──────┴───────┐        │
│                       │ ~/.m2 mount  │        │
│                       │  (host)      │        │
│                       └──────────────┘        │
└─────────────────────────────────────────────────┘
```

## Volume Management

### Persistent Volumes

1. **postgres_data**: Database files
2. **generated_sdks**: Generated SDK files
3. **~/.m2**: Maven local repository (mounted from host)

### View Volumes

```bash
docker volume ls | grep eventregistry
```

### Inspect Volume

```bash
docker volume inspect freemarker-demo_postgres_data
docker volume inspect freemarker-demo_generated_sdks
```

## Common Operations

### Rebuild Application

```bash
# Stop services
docker-compose down

# Rebuild and start
docker-compose up -d --build
```

### Reset Database

```bash
# Stop services
docker-compose down

# Remove database volume
docker volume rm freemarker-demo_postgres_data

# Start fresh
docker-compose up -d
```

### Execute Commands in Container

```bash
# Access application container
docker-compose exec app bash

# Access PostgreSQL container
docker-compose exec postgres psql -U postgres -d eventregistry
```

### View Generated SDKs

```bash
docker-compose exec app ls -la /app/generated-sdks
```

### Check Maven Published SDKs

```bash
# On host machine (SDKs are published to host's ~/.m2)
ls -la ~/.m2/repository/com/
```

## Environment Variables

Override in `docker-compose.yml` or via `.env` file:

```yaml
environment:
  # Database
  SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/eventregistry
  SPRING_DATASOURCE_USERNAME: postgres
  SPRING_DATASOURCE_PASSWORD: postgres
  
  # JPA
  SPRING_JPA_HIBERNATE_DDL_AUTO: create-drop
  SPRING_JPA_SHOW_SQL: true
  
  # SDK Generation
  EVENTREGISTRY_SDK_WORKSPACE: /app/generated-sdks
  
  # Server
  SERVER_PORT: 8080
  
  # JVM
  JAVA_OPTS: -Xmx512m -Xms256m
```

## Troubleshooting

### Application Won't Start

1. Check if PostgreSQL is healthy:
   ```bash
   docker-compose ps postgres
   ```

2. Check application logs:
   ```bash
   docker-compose logs app
   ```

3. Ensure no port conflicts:
   ```bash
   lsof -i :8080
   lsof -i :5432
   ```

### Database Connection Issues

```bash
# Test PostgreSQL connection
docker-compose exec postgres pg_isready -U postgres

# Connect to database
docker-compose exec postgres psql -U postgres -d eventregistry

# Check tables
docker-compose exec postgres psql -U postgres -d eventregistry -c "\dt"
```

### SDK Generation Fails

```bash
# Check if Gradle is installed in container
docker-compose exec app gradle --version

# Check SDK workspace
docker-compose exec app ls -la /app/generated-sdks

# Check disk space
docker-compose exec app df -h
```

### Out of Memory

Increase memory in `docker-compose.yml`:

```yaml
environment:
  JAVA_OPTS: -Xmx1024m -Xms512m
```

Or add resource limits:

```yaml
deploy:
  resources:
    limits:
      memory: 1G
    reservations:
      memory: 512M
```

## Production Considerations

### Security

1. Change default passwords:
   ```yaml
   environment:
     POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
   ```

2. Use secrets:
   ```yaml
   secrets:
     - postgres_password
   ```

3. Don't expose PostgreSQL port externally

### Performance

1. Add resource limits
2. Use production-grade PostgreSQL image
3. Configure connection pooling
4. Enable JVM tuning

### Monitoring

1. Enable Spring Boot Actuator metrics
2. Add Prometheus/Grafana
3. Configure logging aggregation
4. Set up health check alerts

## Stopping Services

```bash
# Stop services (keep data)
docker-compose stop

# Stop and remove containers (keep volumes)
docker-compose down

# Stop, remove containers and volumes (DESTRUCTIVE)
docker-compose down -v
```

## Useful Commands

```bash
# View resource usage
docker stats

# Clean up unused resources
docker system prune -a

# View networks
docker network ls

# Inspect network
docker network inspect freemarker-demo_eventregistry-network

# Export database
docker-compose exec postgres pg_dump -U postgres eventregistry > backup.sql

# Import database
docker-compose exec -T postgres psql -U postgres eventregistry < backup.sql
```

## Integration with CI/CD

### GitHub Actions Example

```yaml
name: Build and Test

on: [push]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Build and test with Docker Compose
        run: |
          docker-compose up -d
          docker-compose exec -T app ./gradlew test
          docker-compose down
```

## Next Steps

After services are running:

1. Access Swagger UI: http://localhost:8080/swagger-ui.html
2. Follow [QUICKSTART.md](QUICKSTART.md) to generate your first SDK
3. Generated SDKs will be available in your host's `~/.m2/repository`

## Support

For issues:
1. Check logs: `docker-compose logs`
2. Verify health: `docker-compose ps`
3. Review [README.md](README.md) for application details

