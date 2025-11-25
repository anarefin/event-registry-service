package com.example.clientdemo.service;

import com.example.clientdemo.listener.OrderEventListener;
import com.example.ecommerce.ecommerceplatform.config.ConsumerConfig;
import com.example.ecommerce.ecommerceplatform.consumer.EventConsumer;
import com.example.ecommerce.ecommerceplatform.consumer.RabbitMQEventConsumer;
import com.example.ecommerce.ecommerceplatform.model.OrderCreatedEvent;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service to manage consumer SDK lifecycle
 * 
 * Note: After generating the consumer SDK, uncomment and update
 * the imports and lifecycle methods with actual SDK classes.
 * 
 * Example imports:
 * import com.eventregistry.sdk.projectname.config.ConsumerConfig;
 * import com.eventregistry.sdk.projectname.consumer.EventConsumer;
 * import com.eventregistry.sdk.projectname.consumer.RabbitMQEventConsumer;
 * import com.eventregistry.sdk.projectname.model.OrderCreatedEvent;
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ConsumerService {

    private final ConsumerConfig consumerConfig;
    private final OrderEventListener orderEventListener;
    private EventConsumer eventConsumer;

    /**
     * Initialize and start the consumer
     */
    @PostConstruct
    public void startConsumer() {
        log.info("Starting RabbitMQ event consumer...");
        
        try {
            eventConsumer = new RabbitMQEventConsumer(consumerConfig);
            eventConsumer.subscribe(OrderCreatedEvent.class, orderEventListener);
            eventConsumer.start();
            
            log.info("RabbitMQ event consumer started successfully");
            log.info("Listening on queue: {}", consumerConfig.getQueueName());
            log.info("Exchange: {}", consumerConfig.getExchange());
            log.info("Routing Key: {}", consumerConfig.getRoutingKey());
            
        } catch (Exception e) {
            log.error("Failed to start event consumer", e);
            throw new RuntimeException("Failed to start event consumer", e);
        }
    }

    /**
     * Stop the consumer on shutdown
     */
    @PreDestroy
    public void stopConsumer() {
        log.info("Stopping RabbitMQ event consumer...");
        
        if (eventConsumer != null) {
            try {
                eventConsumer.stop();
                log.info("RabbitMQ event consumer stopped successfully");
            } catch (Exception e) {
                log.error("Error stopping event consumer", e);
            }
        }
    }
}

