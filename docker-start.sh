#!/bin/bash

echo "========================================="
echo "Event Registry Service - Docker Startup"
echo "========================================="

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    echo "   Visit: https://docs.docker.com/get-docker/"
    exit 1
fi

# Check if Docker Compose is installed
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose first."
    echo "   Visit: https://docs.docker.com/compose/install/"
    exit 1
fi

echo ""
echo "✅ Docker and Docker Compose are installed"
echo ""

# Check if Docker daemon is running
if ! docker info &> /dev/null; then
    echo "❌ Docker daemon is not running. Please start Docker."
    exit 1
fi

echo "✅ Docker daemon is running"
echo ""

# Stop and remove existing containers
echo "🧹 Cleaning up existing containers..."
docker-compose down 2>/dev/null

echo ""
echo "🏗️  Building and starting services..."
echo ""

# Build and start services
docker-compose up -d --build

echo ""
echo "⏳ Waiting for services to be healthy..."
echo ""

# Wait for PostgreSQL
max_attempts=30
attempt=0
until docker-compose exec -T postgres pg_isready -U postgres &> /dev/null || [ $attempt -eq $max_attempts ]; do
    echo "   Waiting for PostgreSQL... (attempt $((attempt+1))/$max_attempts)"
    sleep 2
    attempt=$((attempt+1))
done

if [ $attempt -eq $max_attempts ]; then
    echo ""
    echo "❌ PostgreSQL failed to start. Check logs:"
    echo "   docker-compose logs postgres"
    exit 1
fi

echo "   ✅ PostgreSQL is ready"

# Wait for application
attempt=0
until curl -sf http://localhost:8080/actuator/health &> /dev/null || [ $attempt -eq $max_attempts ]; do
    echo "   Waiting for application... (attempt $((attempt+1))/$max_attempts)"
    sleep 3
    attempt=$((attempt+1))
done

if [ $attempt -eq $max_attempts ]; then
    echo ""
    echo "❌ Application failed to start. Check logs:"
    echo "   docker-compose logs app"
    exit 1
fi

echo "   ✅ Application is ready"
echo ""
echo "========================================="
echo "✅ All services are running!"
echo "========================================="
echo ""
echo "🌐 Access the application:"
echo "   Application:  http://localhost:8080"
echo "   Swagger UI:   http://localhost:8080/swagger-ui.html"
echo "   Health Check: http://localhost:8080/actuator/health"
echo ""
echo "📊 View logs:"
echo "   All services: docker-compose logs -f"
echo "   Application:  docker-compose logs -f app"
echo "   PostgreSQL:   docker-compose logs -f postgres"
echo ""
echo "🛑 Stop services:"
echo "   docker-compose down"
echo ""
echo "📚 For more information, see DOCKER.md"
echo ""

