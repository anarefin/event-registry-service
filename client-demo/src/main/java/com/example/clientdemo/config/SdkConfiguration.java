package com.example.clientdemo.config;

import com.example.ecommerce.ecommerceplatform.config.ConsumerConfig;
import com.example.ecommerce.ecommerceplatform.config.PublisherConfig;
import com.example.ecommerce.ecommerceplatform.publisher.EventPublisher;
import com.example.ecommerce.ecommerceplatform.publisher.RabbitMQEventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Producer and Consumer SDKs
 * 
 * SETUP INSTRUCTIONS:
 * ====================
 * 1. Generate SDK using Event Registry Service:
 *    - Use Postman collection: "Event-Registry-Service.postman_collection.json"
 *    - Create a project (e.g., "ecommerce-platform")
 *    - Register events (e.g., "order.created")
 *    - Generate Producer SDK via POST /api/projects/{projectId}/generate-sdk
 * 
 * 2. Install SDK to Maven Local:
 *    - Navigate to generated SDK directory (check response.sdkPath)
 *    - Run: gradle publishToMavenLocal
 * 
 * 3. Update build.gradle:
 *    - Add SDK dependency with Maven coordinates from API response
 *    - Example: implementation 'com.eventregistry.sdk:ecommerce-platform-producer-sdk:1.0.0'
 *    - Run: ./gradlew clean build --refresh-dependencies
 * 
 * 4. Update imports below:
 *    - Replace 'projectname' with your actual project name from the SDK package
 *    - Uncomment the imports and bean methods
 * 
 * Example package structure:
 * - com.eventregistry.sdk.ecommerceplatform.config.PublisherConfig
 * - com.eventregistry.sdk.ecommerceplatform.publisher.EventPublisher
 * - com.eventregistry.sdk.ecommerceplatform.publisher.RabbitMQEventPublisher
 * 
 * Required imports (update package name):
 * import com.eventregistry.sdk.projectname.config.PublisherConfig;
 * import com.eventregistry.sdk.projectname.config.ConsumerConfig;
 * import com.eventregistry.sdk.projectname.publisher.EventPublisher;
 * import com.eventregistry.sdk.projectname.publisher.RabbitMQEventPublisher;
 */
@Configuration
public class SdkConfiguration {

    @Value("${sdk.rabbitmq.host}")
    private String host;

    @Value("${sdk.rabbitmq.port}")
    private int port;

    @Value("${sdk.rabbitmq.username}")
    private String username;

    @Value("${sdk.rabbitmq.password}")
    private String password;

    @Value("${sdk.rabbitmq.virtual-host}")
    private String virtualHost;

    @Value("${sdk.producer.exchange}")
    private String producerExchange;

    @Value("${sdk.producer.routing-key}")
    private String producerRoutingKey;

    @Value("${sdk.consumer.exchange}")
    private String consumerExchange;

    @Value("${sdk.consumer.queue-name}")
    private String queueName;

    @Value("${sdk.consumer.routing-key}")
    private String consumerRoutingKey;

    /**
     * Producer SDK Bean
     * 
     * INSTRUCTIONS: After generating and installing the Producer SDK:
     * 1. Uncomment the import statements at the top of this file
     * 2. Replace 'projectname' in the imports with your actual project name
     * 3. Uncomment the @Bean annotation and method below
     * 4. Ensure application.yml has correct RabbitMQ configuration
     * 
     * Example usage in your service:
     * @Autowired
     * private EventPublisher eventPublisher;
     * 
     * eventPublisher.publishOrderCreated(orderCreatedEvent);
     */
    
    @Bean
    public EventPublisher eventPublisher() {
        PublisherConfig config = PublisherConfig.builder()
                .host(host)
                .port(port)
                .username(username)
                .password(password)
                .virtualHost(virtualHost)
                .exchange(producerExchange)
                .routingKey(producerRoutingKey)
                .build();
        
        return new RabbitMQEventPublisher(config);
    }

    /**
     * Consumer SDK Configuration Bean
     * 
     * INSTRUCTIONS: After generating and installing the Consumer SDK:
     * 1. Uncomment the import statements at the top of this file
     * 2. Replace 'projectname' in the imports with your actual project name
     * 3. Uncomment the @Bean annotation and method below
     * 4. Implement a MessageListener to handle incoming events
     * 
     * Example usage with listener:
     * @Component
     * public class OrderEventListener implements MessageListener<OrderCreated> {
     *     @Override
     *     public void onMessage(OrderCreated event) {
     *         // Handle the event
     *     }
     * }
     */
    
    @Bean
    public ConsumerConfig consumerConfig() {
        return ConsumerConfig.builder()
                .host(host)
                .port(port)
                .username(username)
                .password(password)
                .virtualHost(virtualHost)
                .exchange(consumerExchange)
                .queueName(queueName)
                .routingKey(consumerRoutingKey)
                .build();
    }
}

