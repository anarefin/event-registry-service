<!-- c8cb691c-f83e-4330-95eb-80237a1ac2b7 0178ffab-84c6-43eb-83da-4ea0dc19b87c -->
# Event Registry Service with SDK Generation & Maven Publishing

## Architecture Overview

The system consists of:

- **Spring Boot REST API** - Manage projects, events, and trigger SDK generation
- **PostgreSQL Database** - Store projects, events, schemas (JSONB), and versions
- **FreeMarker Template Engine** - Generate complete Gradle-based Java SDKs
- **SDK Generator Service** - Process templates, build, and publish to local Maven repository

## Technology Stack

- **JDK**: 21
- **Spring Boot**: 3.5.x
- **PostgreSQL**: 17
- **FreeMarker**: 2.3.33 (latest compatible with Spring Boot 3.5)
- **RabbitMQ AMQP Client**: 5.22.0 (latest stable)
- **JSON Schema Validator**: 1.5.3 (latest stable from com.networknt)
- **Jackson**: 2.18.x (comes with Spring Boot)
- **Lombok**: 1.18.36 (latest stable)
- **Gradle**: 8.11 (latest stable)

## Implementation Breakdown

### 1. Project Setup & Dependencies

**Task 1.1: Initialize Gradle Spring Boot project**

- Create `build.gradle` with Spring Boot 3.5.x and JDK 21
- Add dependencies: Spring Web, Spring Data JPA, PostgreSQL driver
- Add FreeMarker 2.3.33, Jackson (auto-included), Lombok
- Add JSON Schema validator (com.networknt:json-schema-validator:1.5.3)
- Configure Gradle to use Java 21

**Task 1.2: Create project structure**

```
freemarker-demo/
├── build.gradle
├── settings.gradle
├── gradle/wrapper/
├── src/main/
│   ├── java/com/eventregistry/
│   │   ├── EventRegistryApplication.java
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   ├── dto/
│   │   └── generator/
│   └── resources/
│       ├── application.yml
│       └── templates/
│           ├── producer/
│           ├── consumer/
│           └── shared/
└── src/test/
```

**Task 1.3: Configure application.yml**

- PostgreSQL 17 datasource configuration
- JPA DDL auto mode (create-drop for POC)
- Hibernate dialect for PostgreSQL
- FreeMarker template loader configuration
- SDK generation workspace directory (./generated-sdks/)

### 2. Database Schema Design

**Task 2.1: Create JPA entities with proper annotations**

Since we're not using Flyway for POC, JPA will auto-generate tables:

- `Project` entity: id (UUID), name, groupId, description, createdAt
- `Event` entity: id (UUID), project, name, exchange, routingKey, fanoutEnabled, createdAt
- `EventVersion` entity: id (UUID), event, version, schema (String @Type(JsonType)), status, createdAt
- `SdkGenerationHistory` entity: id (UUID), project, sdkType, version, mavenCoordinates, status, generatedAt

**Task 2.2: Database configuration**

- Use Hibernate to auto-create tables
- Configure PostgreSQL JSONB support for schema field
- Add proper indexes via JPA annotations (@Index)
- Use UUID as primary key strategy

### 3. Domain Models & Repositories

**Task 3.1: Create JPA entities**

- `Project.java` - with groupId for Maven coordinates, @Table, @Entity
- `Event.java` - with exchange/routing key details, @ManyToOne relationship
- `EventVersion.java` - with JSONB schema storage using Hibernate JSON type
- `SdkGenerationHistory.java` - with mavenCoordinates field

**Task 3.2: Create repositories**

- ProjectRepository extends JpaRepository<Project, UUID>
- EventRepository extends JpaRepository<Event, UUID>
- EventVersionRepository extends JpaRepository<EventVersion, UUID>
- SdkGenerationHistoryRepository with custom queries

**Task 3.3: Create DTOs**

- ProjectRequest/Response, EventRequest/Response
- EventVersionRequest/Response (with schema as String/JsonNode)
- SdkGenerationRequest/Response

### 4. REST API Endpoints

**Task 4.1: ProjectController**

- `POST /api/projects` - Create project (name, groupId, description)
- `GET /api/projects/{id}` - Get project details
- `GET /api/projects` - List all projects

**Task 4.2: EventController**

- `POST /api/projects/{projectId}/events` - Register event
- `GET /api/projects/{projectId}/events` - List events for project
- `GET /api/events/{eventId}` - Get event details

**Task 4.3: EventVersionController**

- `POST /api/events/{eventId}/versions` - Add event version with JSON schema
- `GET /api/events/{eventId}/versions` - List versions for event
- `GET /api/events/{eventId}/versions/{version}` - Get specific version

**Task 4.4: SdkGeneratorController**

- `POST /api/projects/{projectId}/generate-sdk` - Generate & publish SDK (body: {sdkType: "producer"|"consumer", version: "1.0.0"})
- `GET /api/projects/{projectId}/sdks` - List generated SDKs for project
- `GET /api/sdks/{id}/info` - Get SDK Maven coordinates and status

### 5. FreeMarker Templates Structure

**Task 5.1: Producer SDK Templates**

Create in `src/main/resources/templates/producer/`:

- `build.gradle.ftl` - Include maven-publish plugin, RabbitMQ 5.22.0, Jackson dependencies
- `settings.gradle.ftl` - Project name from data model
- `src/main/java/package-path/model/EventModel.java.ftl` - POJO classes from JSON schema
- `src/main/java/package-path/publisher/EventPublisher.java.ftl` - Publisher interface
- `src/main/java/package-path/publisher/RabbitMQEventPublisher.java.ftl` - Implementation with connection pooling
- `src/main/java/package-path/config/PublisherConfig.java.ftl` - Configuration class
- `src/main/java/package-path/config/RabbitMQConfig.java.ftl` - RabbitMQ connection config
- `src/main/java/package-path/util/JsonSerializer.java.ftl` - Jackson serialization utility
- `README.md.ftl` - Usage instructions with Maven coordinates

**Task 5.2: Consumer SDK Templates**

Create in `src/main/resources/templates/consumer/`:

- `build.gradle.ftl` - Include maven-publish plugin, RabbitMQ 5.22.0, Jackson dependencies
- `settings.gradle.ftl` - Project name from data model
- `src/main/java/package-path/model/EventModel.java.ftl` - POJO classes from JSON schema
- `src/main/java/package-path/consumer/EventConsumer.java.ftl` - Consumer interface
- `src/main/java/package-path/consumer/RabbitMQEventConsumer.java.ftl` - Implementation with connection pooling
- `src/main/java/package-path/consumer/MessageListener.java.ftl` - Listener interface for callbacks
- `src/main/java/package-path/config/ConsumerConfig.java.ftl` - Configuration class
- `src/main/java/package-path/config/RabbitMQConfig.java.ftl` - RabbitMQ connection config
- `src/main/java/package-path/util/JsonDeserializer.java.ftl` - Jackson deserialization utility
- `README.md.ftl` - Usage instructions with Maven coordinates

**Task 5.3: Maven Publishing Configuration in build.gradle.ftl**

```groovy
plugins {
    id 'java-library'
    id 'maven-publish'
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

group = '${groupId}'
version = '${version}'

repositories {
    mavenCentral()
}

dependencies {
    implementation 'com.rabbitmq:amqp-client:5.22.0'
    implementation 'com.fasterxml.jackson.core:jackson-databind:2.18.1'
    implementation 'org.slf4j:slf4j-api:2.0.16'
}

publishing {
    publications {
        mavenJava(MavenPublication) {
            from components.java
            groupId = '${groupId}'
            artifactId = '${artifactId}'
            version = '${version}'
        }
    }
}
```

### 6. Schema to Java Conversion

**Task 6.1: Create JsonSchemaParser.java**

- Parse JSON Schema document using Jackson
- Extract properties, types, required fields, descriptions
- Handle nested objects and arrays
- Support common JSON Schema keywords (type, properties, required, enum, format)

**Task 6.2: Create JavaTypeMapper.java**

- Map JSON Schema types to Java types:
  - string → String
  - integer → Long
  - number → Double
  - boolean → Boolean
  - array → List<T>
  - object → Nested class
- Handle formats: date-time → LocalDateTime, date → LocalDate, email → String
- Handle enums → Java enum class
- Handle nullable fields → wrapper types

**Task 6.3: Create JavaClassGenerator.java**

- Generate Java class structure from parsed schema
- Add private fields with proper types
- Generate getters/setters
- Generate constructors (no-arg and all-args)
- Add Jackson annotations (@JsonProperty, @JsonFormat, etc.)
- Handle nested classes (static inner classes)
- Generate proper imports

### 7. SDK Generation Service

**Task 7.1: Create TemplateService.java**

- Initialize FreeMarker Configuration
- Set template loader to classpath (templates/)
- Configure FreeMarker settings (encoding, error handling)
- Method: processTemplate(templateName, dataModel) → String
- Return generated file content

**Task 7.2: Create SdkGeneratorService.java**

Core orchestration service:

- Fetch project from database by ID
- Fetch all events for the project
- Fetch latest event versions with schemas
- Validate each JSON schema using com.networknt validator
- Convert schemas to Java class definitions using JavaClassGenerator
- Build comprehensive data model for FreeMarker:
  - Project info (groupId, name)
  - SDK metadata (artifactId, version, sdkType)
  - List of event classes with fields
  - Exchange and routing key configurations
- Process all templates for the SDK type
- Write generated files to temporary directory with proper structure
- Return generation result with file paths

**Task 7.3: Create GradleBuildService.java**

- Create method: buildAndPublish(sdkDirectory) → MavenCoordinates
- Copy gradle wrapper to SDK directory or generate: `gradle wrapper`
- Execute Gradle build: `./gradlew build` using ProcessBuilder
- Capture and log build output
- On success, execute: `./gradlew publishToMavenLocal`
- Parse console output or verify in ~/.m2/repository/
- Return Maven coordinates (groupId:artifactId:version)
- Handle build failures with detailed error messages

**Task 7.4: Create artifact naming strategy**

- Group ID: from project.groupId (e.g., `com.mycompany.events`)
- Artifact ID: `{project-name}-{sdk-type}-sdk` (e.g., `payment-producer-sdk`)
- Version: from request parameter (e.g., `1.0.0`)
- Sanitize project name: lowercase, replace spaces with hyphens

**Task 7.5: Save generation history**

- Create SdkGenerationHistory entity
- Store Maven coordinates (formatted string)
- Store generation status (SUCCESS/FAILED/IN_PROGRESS)
- Store SDK type (PRODUCER/CONSUMER)
- Store generated SDK directory path
- Store generation timestamp
- Link to project entity

### 8. Testing & Validation

**Task 8.1: Unit tests**

- Test JsonSchemaParser with various schema structures
- Test JavaTypeMapper type conversions
- Test JavaClassGenerator output
- Test template processing with mock data
- Use JUnit 5 and Mockito

**Task 8.2: Integration tests**

- Use @SpringBootTest with TestContainers for PostgreSQL 17
- Test full SDK generation flow
- Test REST API endpoints
- Verify generated file structure and content
- Mock Gradle execution for faster tests

**Task 8.3: End-to-end validation**

- Create example project via API
- Register events with sample schemas
- Generate producer SDK
- Generate consumer SDK
- Manually verify SDKs in ~/.m2/repository/
- Create separate test consumer project
- Add dependency to generated SDK
- Verify SDK compiles and can be imported

### 9. Documentation & Examples

**Task 9.1: Create example schemas**

Create in `src/main/resources/examples/`:

- `payment-event-schema.json` - Simple event with basic types
- `user-registration-schema.json` - Event with nested objects
- `order-created-schema.json` - Event with arrays and enums

**Task 9.2: Create usage guide (README.md)**

- Project overview and architecture
- Prerequisites (JDK 21, PostgreSQL 17, Gradle)
- How to run the application
- API usage examples with curl commands
- Step-by-step guide:

  1. Create project
  2. Register events
  3. Add event versions with schemas
  4. Generate SDKs
  5. Use generated SDK in another project

- Sample build.gradle showing dependency on generated SDK
- Troubleshooting common issues

**Task 9.3: Create API documentation**

- Add SpringDoc OpenAPI dependency
- Add @Operation, @ApiResponse annotations to controllers
- Access Swagger UI at /swagger-ui.html
- Document request/response examples

## Key Technical Details

### Generated SDK Maven Coordinates Example

```
Group: com.mycompany.events
Artifact: payment-producer-sdk
Version: 1.0.0

Dependency in other projects (Gradle):
implementation 'com.mycompany.events:payment-producer-sdk:1.0.0'

Dependency in other projects (Maven):
<dependency>
    <groupId>com.mycompany.events</groupId>
    <artifactId>payment-producer-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Local Maven Repository Location

- Linux/Mac: `~/.m2/repository/`
- Windows: `%USERPROFILE%\.m2\repository\`

### Example: Payment Event Schema

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "properties": {
    "orderId": {
      "type": "string",
      "description": "Unique order identifier"
    },
    "amount": {
      "type": "number",
      "description": "Payment amount"
    },
    "currency": {
      "type": "string",
      "enum": ["USD", "EUR", "GBP"]
    },
    "timestamp": {
      "type": "string",
      "format": "date-time"
    }
  },
  "required": ["orderId", "amount", "currency"]
}
```

### High-Level API Example (Producer)

```java
// Configuration
PublisherConfig config = PublisherConfig.builder()
    .host("localhost")
    .port(5672)
    .username("guest")
    .password("guest")
    .exchange("events.exchange")
    .build();

// Usage
EventPublisher publisher = new RabbitMQEventPublisher(config);
PaymentEvent event = new PaymentEvent("ORD123", 99.99, "USD", LocalDateTime.now());
publisher.publish(event);
publisher.close();
```

### High-Level API Example (Consumer)

```java
// Configuration
ConsumerConfig config = ConsumerConfig.builder()
    .host("localhost")
    .port(5672)
    .username("guest")
    .password("guest")
    .queueName("payment.queue")
    .build();

// Usage
EventConsumer consumer = new RabbitMQEventConsumer(config);
consumer.subscribe(PaymentEvent.class, event -> {
    System.out.println("Received payment: " + event.getOrderId());
    // Process event
});
consumer.start();
```

## Application Configuration (application.yml)

```yaml
spring:
  application:
    name: event-registry-service
  datasource:
    url: jdbc:postgresql://localhost:5432/eventregistry
    username: postgres
    password: postgres
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop  # For POC only
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
    show-sql: true
  freemarker:
    template-loader-path: classpath:/templates/
    charset: UTF-8

eventregistry:
  sdk:
    workspace: ./generated-sdks
    default-group-id: com.eventregistry.sdk
```

## Dependencies Summary

**build.gradle:**

```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '3.5.0'
    id 'io.spring.dependency-management' version '1.1.7'
}

java {
    sourceCompatibility = '21'
}

dependencies {
    // Spring Boot
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    
    // PostgreSQL
    runtimeOnly 'org.postgresql:postgresql:42.7.4'
    
    // FreeMarker
    implementation 'org.springframework.boot:spring-boot-starter-freemarker'
    
    // JSON Schema Validator
    implementation 'com.networknt:json-schema-validator:1.5.3'
    
    // Lombok
    compileOnly 'org.projectlombok:lombok:1.18.36'
    annotationProcessor 'org.projectlombok:lombok:1.18.36'
    
    // SpringDoc OpenAPI
    implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:2.7.0'
    
    // Testing
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testImplementation 'org.testcontainers:postgresql:1.20.4'
    testImplementation 'org.testcontainers:junit-jupiter:1.20.4'
}
```

## Implementation Order

1. **Foundation** (Tasks 1.1 - 1.3): Setup project, dependencies, configuration
2. **Data Layer** (Tasks 2.1 - 3.3): Database entities, repositories, DTOs
3. **API Layer** (Tasks 4.1 - 4.3): REST controllers for project/event management
4. **Schema Processing** (Tasks 6.1 - 6.3): JSON Schema to Java conversion
5. **Templates** (Tasks 5.1 - 5.3): FreeMarker templates for SDKs
6. **Generation** (Tasks 7.1 - 7.5): SDK generation services
7. **Generation API** (Task 4.4): REST endpoints for SDK generation
8. **Testing** (Tasks 8.1 - 8.3): Unit, integration, E2E tests
9. **Documentation** (Tasks 9.1 - 9.3): Examples, guides, API docs

### To-dos

- [ ] Initialize Spring Boot project with Gradle, dependencies, and application structure
- [ ] Create PostgreSQL schema with Flyway migrations for projects, events, and versions
- [ ] Implement JPA entities, repositories, and DTOs for domain model
- [ ] Build REST controllers for project and event management
- [ ] Implement JSON Schema to Java type converter utility
- [ ] Create FreeMarker templates for Producer SDK (build.gradle, Java classes, config)
- [ ] Create FreeMarker templates for Consumer SDK (build.gradle, Java classes, config)
- [ ] Implement SDK generation service that processes templates and creates artifacts
- [ ] Add REST endpoints for triggering SDK generation and downloading artifacts
- [ ] Create tests and validate end-to-end SDK generation flow