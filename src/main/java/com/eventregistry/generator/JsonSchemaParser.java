package com.eventregistry.generator;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class JsonSchemaParser {
    
    private final ObjectMapper objectMapper;
    
    public ParsedSchema parse(String schemaJson) {
        try {
            JsonNode schemaNode = objectMapper.readTree(schemaJson);
            return parseSchema(schemaNode);
        } catch (Exception e) {
            log.error("Failed to parse JSON schema", e);
            throw new RuntimeException("Failed to parse JSON schema: " + e.getMessage());
        }
    }
    
    private ParsedSchema parseSchema(JsonNode schemaNode) {
        ParsedSchema schema = new ParsedSchema();
        
        if (schemaNode.has("type")) {
            schema.setType(schemaNode.get("type").asText());
        }
        
        if (schemaNode.has("properties")) {
            schema.setProperties(parseProperties(schemaNode.get("properties")));
        }
        
        if (schemaNode.has("required")) {
            Set<String> required = new HashSet<>();
            schemaNode.get("required").forEach(node -> required.add(node.asText()));
            schema.setRequired(required);
        }
        
        if (schemaNode.has("description")) {
            schema.setDescription(schemaNode.get("description").asText());
        }
        
        return schema;
    }
    
    private Map<String, PropertyDefinition> parseProperties(JsonNode propertiesNode) {
        Map<String, PropertyDefinition> properties = new LinkedHashMap<>();
        
        propertiesNode.fields().forEachRemaining(entry -> {
            String fieldName = entry.getKey();
            JsonNode fieldNode = entry.getValue();
            properties.put(fieldName, parseProperty(fieldNode));
        });
        
        return properties;
    }
    
    private PropertyDefinition parseProperty(JsonNode propertyNode) {
        PropertyDefinition property = new PropertyDefinition();
        
        if (propertyNode.has("type")) {
            property.setType(propertyNode.get("type").asText());
        }
        
        if (propertyNode.has("description")) {
            property.setDescription(propertyNode.get("description").asText());
        }
        
        if (propertyNode.has("format")) {
            property.setFormat(propertyNode.get("format").asText());
        }
        
        if (propertyNode.has("enum")) {
            List<String> enumValues = new ArrayList<>();
            propertyNode.get("enum").forEach(node -> enumValues.add(node.asText()));
            property.setEnumValues(enumValues);
        }
        
        if (propertyNode.has("items")) {
            property.setItems(parseProperty(propertyNode.get("items")));
        }
        
        if (propertyNode.has("properties")) {
            property.setNestedProperties(parseProperties(propertyNode.get("properties")));
        }
        
        return property;
    }
    
    @Data
    public static class ParsedSchema {
        private String type;
        private Map<String, PropertyDefinition> properties;
        private Set<String> required = new HashSet<>();
        private String description;
    }
    
    @Data
    public static class PropertyDefinition {
        private String type;
        private String description;
        private String format;
        private List<String> enumValues;
        private PropertyDefinition items;  // For array types
        private Map<String, PropertyDefinition> nestedProperties;  // For object types
    }
}

