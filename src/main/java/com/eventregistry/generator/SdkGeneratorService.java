package com.eventregistry.generator;

import com.eventregistry.entity.Event;
import com.eventregistry.entity.EventVersion;
import com.eventregistry.entity.Project;
import com.eventregistry.entity.SdkGenerationHistory;
import com.eventregistry.repository.EventRepository;
import com.eventregistry.repository.EventVersionRepository;
import com.eventregistry.repository.ProjectRepository;
import com.eventregistry.repository.SdkGenerationHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SdkGeneratorService {
    
    private final ProjectRepository projectRepository;
    private final EventRepository eventRepository;
    private final EventVersionRepository eventVersionRepository;
    private final TemplateService templateService;
    private final JsonSchemaParser jsonSchemaParser;
    private final JavaClassGenerator javaClassGenerator;
    private final GradleBuildService gradleBuildService;
    private final SdkGenerationHistoryRepository sdkGenerationHistoryRepository;
    
    @Value("${eventregistry.sdk.workspace}")
    private String sdkWorkspace;
    
    @Transactional
    public UUID generateSdk(UUID projectId, String sdkType, String version) {
        log.info("Starting SDK generation for project: {}, type: {}, version: {}", projectId, sdkType, version);
        
        // Create generation history record
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found: " + projectId));
        
        SdkGenerationHistory history = SdkGenerationHistory.builder()
                .project(project)
                .sdkType(SdkGenerationHistory.SdkType.valueOf(sdkType.toUpperCase()))
                .version(version)
                .status(SdkGenerationHistory.GenerationStatus.IN_PROGRESS)
                .build();
        
        history = sdkGenerationHistoryRepository.save(history);
        
        try {
            // Generate SDK
            String sdkPath = generateSdkInternal(project, sdkType, version);
            
            // Build and publish
            String mavenCoordinates = gradleBuildService.buildAndPublish(sdkPath);
            
            // Update history
            history.setStatus(SdkGenerationHistory.GenerationStatus.SUCCESS);
            history.setSdkPath(sdkPath);
            history.setMavenCoordinates(mavenCoordinates);
            sdkGenerationHistoryRepository.save(history);
            
            log.info("SDK generation completed successfully: {}", mavenCoordinates);
            return history.getId();
            
        } catch (Exception e) {
            log.error("SDK generation failed", e);
            history.setStatus(SdkGenerationHistory.GenerationStatus.FAILED);
            history.setErrorMessage(e.getMessage());
            sdkGenerationHistoryRepository.save(history);
            throw new RuntimeException("SDK generation failed: " + e.getMessage(), e);
        }
    }
    
    private String generateSdkInternal(Project project, String sdkType, String version) throws IOException {
        log.info("Generating SDK files for project: {}", project.getName());
        
        // Fetch events and their schemas
        List<Event> events = eventRepository.findByProjectId(project.getId());
        if (events.isEmpty()) {
            throw new RuntimeException("No events found for project: " + project.getName());
        }
        
        // Generate Java classes from schemas
        List<EventClassData> eventClasses = new ArrayList<>();
        for (Event event : events) {
            List<EventVersion> activeVersions = eventVersionRepository.findLatestActiveVersionByEventId(event.getId());
            if (!activeVersions.isEmpty()) {
                EventVersion eventVersion = activeVersions.get(0); // Get the latest (first) active version
                JsonSchemaParser.ParsedSchema parsedSchema = jsonSchemaParser.parse(eventVersion.getSchema());
                
                String className = toJavaClassName(event.getName()) + "Event";
                JavaClassGenerator.JavaClassDefinition classDef = 
                        javaClassGenerator.generateClassDefinition(className, parsedSchema);
                
                EventClassData eventClassData = new EventClassData();
                eventClassData.setEvent(event);
                eventClassData.setClassDefinition(classDef);
                eventClasses.add(eventClassData);
            }
        }
        
        // Prepare data model
        String artifactId = sanitizeArtifactId(project.getName()) + "-" + sdkType.toLowerCase() + "-sdk";
        String packageName = project.getGroupId() + "." + sanitizePackageName(project.getName());
        
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("projectName", project.getName());
        dataModel.put("groupId", project.getGroupId());
        dataModel.put("artifactId", artifactId);
        dataModel.put("version", version);
        dataModel.put("packageName", packageName);
        
        // Add default values
        Event firstEvent = events.get(0);
        dataModel.put("defaultExchange", firstEvent.getExchange());
        dataModel.put("defaultRoutingKey", firstEvent.getRoutingKey());
        dataModel.put("defaultQueueName", sanitizeArtifactId(project.getName()) + ".queue");
        
        // Add event class names
        List<String> eventClassNames = eventClasses.stream()
                .map(ec -> ec.getClassDefinition().getClassName())
                .collect(Collectors.toList());
        dataModel.put("eventClasses", eventClassNames);
        
        // Create SDK directory
        String sdkPath = sdkWorkspace + "/" + artifactId + "-" + version;
        Path sdkDir = Paths.get(sdkPath);
        Files.createDirectories(sdkDir);
        
        // Generate files based on SDK type
        if ("producer".equalsIgnoreCase(sdkType)) {
            generateProducerSdk(sdkDir, dataModel, eventClasses, packageName);
        } else if ("consumer".equalsIgnoreCase(sdkType)) {
            generateConsumerSdk(sdkDir, dataModel, eventClasses, packageName);
        } else {
            throw new RuntimeException("Invalid SDK type: " + sdkType);
        }
        
        log.info("SDK files generated at: {}", sdkPath);
        return sdkPath;
    }
    
    private void generateProducerSdk(Path sdkDir, Map<String, Object> dataModel, 
                                      List<EventClassData> eventClasses, String packageName) throws IOException {
        // Generate build files
        writeFile(sdkDir, "build.gradle", 
                templateService.processTemplate("producer/build.gradle.ftl", dataModel));
        writeFile(sdkDir, "settings.gradle", 
                templateService.processTemplate("producer/settings.gradle.ftl", dataModel));
        
        // Create package directories
        String packagePath = "src/main/java/" + packageName.replace(".", "/");
        Files.createDirectories(sdkDir.resolve(packagePath + "/model"));
        Files.createDirectories(sdkDir.resolve(packagePath + "/publisher"));
        Files.createDirectories(sdkDir.resolve(packagePath + "/config"));
        Files.createDirectories(sdkDir.resolve(packagePath + "/util"));
        
        // Generate event model classes
        for (EventClassData eventClassData : eventClasses) {
            JavaClassGenerator.JavaClassDefinition classDef = eventClassData.getClassDefinition();
            Map<String, Object> classModel = new HashMap<>(dataModel);
            classModel.put("className", classDef.getClassName());
            classModel.put("description", classDef.getDescription());
            classModel.put("imports", classDef.getImports());
            classModel.put("fields", classDef.getFields());
            
            String classContent = templateService.processTemplate("producer/EventModel.java.ftl", classModel);
            writeFile(sdkDir, packagePath + "/model/" + classDef.getClassName() + ".java", classContent);
        }
        
        // Generate publisher interface and implementation
        writeFile(sdkDir, packagePath + "/publisher/EventPublisher.java",
                templateService.processTemplate("producer/EventPublisher.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/publisher/RabbitMQEventPublisher.java",
                templateService.processTemplate("producer/RabbitMQEventPublisher.java.ftl", dataModel));
        
        // Generate config classes
        writeFile(sdkDir, packagePath + "/config/PublisherConfig.java",
                templateService.processTemplate("producer/PublisherConfig.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/config/RabbitMQConnectionProperties.java",
                templateService.processTemplate("producer/RabbitMQConnectionProperties.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/config/ProducerProperties.java",
                templateService.processTemplate("producer/ProducerProperties.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/config/RabbitMQProducerAutoConfiguration.java",
                templateService.processTemplate("producer/RabbitMQProducerAutoConfiguration.java.ftl", dataModel));
        
        // Generate Spring Boot auto-configuration registration
        String metaInfPath = "src/main/resources/META-INF/spring";
        Files.createDirectories(sdkDir.resolve(metaInfPath));
        writeFile(sdkDir, metaInfPath + "/org.springframework.boot.autoconfigure.AutoConfiguration.imports",
                templateService.processTemplate("producer/spring-boot-autoconfigure.ftl", dataModel));
        
        // Generate utilities
        writeFile(sdkDir, packagePath + "/util/JsonSerializer.java",
                templateService.processTemplate("producer/JsonSerializer.java.ftl", dataModel));
        
        // Generate README
        writeFile(sdkDir, "README.md",
                templateService.processTemplate("producer/README.md.ftl", dataModel));
    }
    
    private void generateConsumerSdk(Path sdkDir, Map<String, Object> dataModel, 
                                      List<EventClassData> eventClasses, String packageName) throws IOException {
        // Generate build files
        writeFile(sdkDir, "build.gradle", 
                templateService.processTemplate("consumer/build.gradle.ftl", dataModel));
        writeFile(sdkDir, "settings.gradle", 
                templateService.processTemplate("consumer/settings.gradle.ftl", dataModel));
        
        // Create package directories
        String packagePath = "src/main/java/" + packageName.replace(".", "/");
        Files.createDirectories(sdkDir.resolve(packagePath + "/model"));
        Files.createDirectories(sdkDir.resolve(packagePath + "/consumer"));
        Files.createDirectories(sdkDir.resolve(packagePath + "/config"));
        Files.createDirectories(sdkDir.resolve(packagePath + "/util"));
        
        // Generate event model classes
        for (EventClassData eventClassData : eventClasses) {
            JavaClassGenerator.JavaClassDefinition classDef = eventClassData.getClassDefinition();
            Map<String, Object> classModel = new HashMap<>(dataModel);
            classModel.put("className", classDef.getClassName());
            classModel.put("description", classDef.getDescription());
            classModel.put("imports", classDef.getImports());
            classModel.put("fields", classDef.getFields());
            
            String classContent = templateService.processTemplate("consumer/EventModel.java.ftl", classModel);
            writeFile(sdkDir, packagePath + "/model/" + classDef.getClassName() + ".java", classContent);
        }
        
        // Generate consumer interface and implementation
        writeFile(sdkDir, packagePath + "/consumer/EventConsumer.java",
                templateService.processTemplate("consumer/EventConsumer.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/consumer/RabbitMQEventConsumer.java",
                templateService.processTemplate("consumer/RabbitMQEventConsumer.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/consumer/MessageListener.java",
                templateService.processTemplate("consumer/MessageListener.java.ftl", dataModel));
        
        // Generate config classes
        writeFile(sdkDir, packagePath + "/config/ConsumerConfig.java",
                templateService.processTemplate("consumer/ConsumerConfig.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/config/RabbitMQConnectionProperties.java",
                templateService.processTemplate("consumer/RabbitMQConnectionProperties.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/config/ConsumerProperties.java",
                templateService.processTemplate("consumer/ConsumerProperties.java.ftl", dataModel));
        writeFile(sdkDir, packagePath + "/config/RabbitMQConsumerAutoConfiguration.java",
                templateService.processTemplate("consumer/RabbitMQConsumerAutoConfiguration.java.ftl", dataModel));
        
        // Generate Spring Boot auto-configuration registration
        String metaInfPath = "src/main/resources/META-INF/spring";
        Files.createDirectories(sdkDir.resolve(metaInfPath));
        writeFile(sdkDir, metaInfPath + "/org.springframework.boot.autoconfigure.AutoConfiguration.imports",
                templateService.processTemplate("consumer/spring-boot-autoconfigure.ftl", dataModel));
        
        // Generate utilities
        writeFile(sdkDir, packagePath + "/util/JsonDeserializer.java",
                templateService.processTemplate("consumer/JsonDeserializer.java.ftl", dataModel));
        
        // Generate README
        writeFile(sdkDir, "README.md",
                templateService.processTemplate("consumer/README.md.ftl", dataModel));
    }
    
    private void writeFile(Path baseDir, String relativePath, String content) throws IOException {
        Path filePath = baseDir.resolve(relativePath);
        Files.createDirectories(filePath.getParent());
        try (FileWriter writer = new FileWriter(filePath.toFile())) {
            writer.write(content);
        }
    }
    
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
    
    /**
     * Converts event names like "order.created" or "user_registered" to valid Java class names like "OrderCreated" or "UserRegistered"
     */
    private String toJavaClassName(String eventName) {
        if (eventName == null || eventName.isEmpty()) {
            return eventName;
        }
        
        // Split by dots, dashes, underscores, or any non-alphanumeric character
        String[] parts = eventName.split("[^a-zA-Z0-9]+");
        StringBuilder className = new StringBuilder();
        
        for (String part : parts) {
            if (part.length() > 0) {
                className.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    className.append(part.substring(1).toLowerCase());
                }
            }
        }
        
        return className.toString();
    }
    
    private String sanitizeArtifactId(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9-]", "-");
    }
    
    private String sanitizePackageName(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9]", "");
    }
    
    private static class EventClassData {
        private Event event;
        private JavaClassGenerator.JavaClassDefinition classDefinition;
        
        public Event getEvent() { return event; }
        public void setEvent(Event event) { this.event = event; }
        
        public JavaClassGenerator.JavaClassDefinition getClassDefinition() { return classDefinition; }
        public void setClassDefinition(JavaClassGenerator.JavaClassDefinition classDefinition) { 
            this.classDefinition = classDefinition; 
        }
    }
}

