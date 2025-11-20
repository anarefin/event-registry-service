package com.eventregistry.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to register a new event")
public class EventRequest {
    
    @NotBlank(message = "Event name is required")
    @Schema(description = "Name of the event", example = "PaymentProcessed")
    private String name;
    
    @NotBlank(message = "Exchange name is required")
    @Schema(description = "RabbitMQ exchange name", example = "events.exchange")
    private String exchange;
    
    @NotBlank(message = "Routing key is required")
    @Schema(description = "RabbitMQ routing key", example = "payment.processed")
    private String routingKey;
    
    @NotNull(message = "Fanout enabled flag is required")
    @Schema(description = "Whether to use fanout exchange", example = "false")
    private Boolean fanoutEnabled;
}

