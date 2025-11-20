# Build stage
FROM gradle:8.11-jdk21 AS build
WORKDIR /app

# Copy gradle files
COPY build.gradle settings.gradle ./

# Download dependencies
RUN gradle dependencies --no-daemon || true

# Copy source code
COPY src src/

# Build the application
RUN gradle build -x test --no-daemon

# Runtime stage - Using JDK instead of JRE for SDK compilation
FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app

# Install Gradle for SDK generation (needed for building generated SDKs)
RUN apt-get update && \
    apt-get install -y wget unzip && \
    wget https://services.gradle.org/distributions/gradle-8.11-bin.zip && \
    unzip gradle-8.11-bin.zip && \
    mv gradle-8.11 /opt/gradle && \
    ln -s /opt/gradle/bin/gradle /usr/bin/gradle && \
    rm gradle-8.11-bin.zip && \
    mkdir -p /bin && \
    ln -sf /usr/bin/dash /bin/sh && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# Create directories for SDK generation
RUN mkdir -p /app/generated-sdks

# Copy the built jar from build stage
COPY --from=build /app/build/libs/*.jar app.jar

# Expose application port
EXPOSE 8080

# Set Java options
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

