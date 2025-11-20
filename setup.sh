#!/bin/bash

# Event Registry Service Setup Script

echo "========================================="
echo "Event Registry Service Setup"
echo "========================================="

# Check Java version
echo ""
echo "Checking Java version..."
if command -v java &> /dev/null; then
    java_version=$(java -version 2>&1 | head -n 1 | awk -F '"' '{print $2}' | awk -F '.' '{print $1}')
    echo "Java version: $java_version"
    if [ "$java_version" -lt 21 ]; then
        echo "❌ Java 21 or higher is required. Please install Java 21."
        exit 1
    fi
    echo "✅ Java version is compatible"
else
    echo "❌ Java is not installed. Please install Java 21."
    exit 1
fi

# Check PostgreSQL
echo ""
echo "Checking PostgreSQL..."
if command -v psql &> /dev/null; then
    echo "✅ PostgreSQL is installed"
else
    echo "⚠️  PostgreSQL command not found. Make sure PostgreSQL 17 is installed and running."
fi

# Create database
echo ""
echo "Creating database (if not exists)..."
psql -U postgres -tc "SELECT 1 FROM pg_database WHERE datname = 'eventregistry'" | grep -q 1 || psql -U postgres -c "CREATE DATABASE eventregistry"
echo "✅ Database ready"

# Generate Gradle wrapper
echo ""
echo "Generating Gradle wrapper..."
if command -v gradle &> /dev/null; then
    gradle wrapper --gradle-version=8.11
    echo "✅ Gradle wrapper generated"
else
    echo "⚠️  Gradle not found. You can download the wrapper manually or install Gradle."
    echo "   Visit: https://gradle.org/install/"
fi

# Create generated-sdks directory
echo ""
echo "Creating SDK workspace directory..."
mkdir -p generated-sdks
echo "✅ SDK workspace created"

echo ""
echo "========================================="
echo "Setup Complete!"
echo "========================================="
echo ""
echo "To run the application:"
echo "  ./gradlew bootRun"
echo ""
echo "Or if gradlew doesn't exist:"
echo "  gradle bootRun"
echo ""
echo "The application will be available at:"
echo "  http://localhost:8080"
echo ""
echo "Swagger UI:"
echo "  http://localhost:8080/swagger-ui.html"
echo ""

