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
    // RabbitMQ Client
    implementation 'com.rabbitmq:amqp-client:5.22.0'
    
    // Jackson for JSON deserialization
    implementation 'com.fasterxml.jackson.core:jackson-databind:2.18.1'
    implementation 'com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.1'
    
    // Logging
    implementation 'org.slf4j:slf4j-api:2.0.16'
    
    // Spring Boot Auto-Configuration
    implementation 'org.springframework.boot:spring-boot-starter:3.2.0'
    implementation 'org.springframework.boot:spring-boot-autoconfigure:3.2.0'
    annotationProcessor 'org.springframework.boot:spring-boot-configuration-processor:3.2.0'
    
    // Lombok for reducing boilerplate
    compileOnly 'org.projectlombok:lombok:1.18.36'
    annotationProcessor 'org.projectlombok:lombok:1.18.36'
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

