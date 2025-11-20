package com.eventregistry.generator;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class JavaTypeMapper {
    
    private static final Map<String, String> TYPE_MAPPING = new HashMap<>();
    
    static {
        TYPE_MAPPING.put("string", "String");
        TYPE_MAPPING.put("integer", "Long");
        TYPE_MAPPING.put("number", "Double");
        TYPE_MAPPING.put("boolean", "Boolean");
    }
    
    public String mapType(JsonSchemaParser.PropertyDefinition property, boolean required) {
        String jsonType = property.getType();
        
        // Handle array types
        if ("array".equals(jsonType) && property.getItems() != null) {
            String itemType = mapType(property.getItems(), true);
            return "List<" + itemType + ">";
        }
        
        // Handle object types (will be nested classes)
        if ("object".equals(jsonType)) {
            return "Object";  // Will be replaced with actual nested class name
        }
        
        // Handle enums
        if (property.getEnumValues() != null && !property.getEnumValues().isEmpty()) {
            return "String";  // Will generate enum type separately
        }
        
        // Handle formats
        if (property.getFormat() != null) {
            switch (property.getFormat()) {
                case "date-time":
                    return "LocalDateTime";
                case "date":
                    return "LocalDate";
                case "time":
                    return "LocalTime";
                case "uuid":
                    return "UUID";
                default:
                    break;
            }
        }
        
        // Default type mapping
        String javaType = TYPE_MAPPING.getOrDefault(jsonType, "Object");
        
        return javaType;
    }
    
    public String getImportForType(String javaType) {
        switch (javaType) {
            case "LocalDateTime":
                return "java.time.LocalDateTime";
            case "LocalDate":
                return "java.time.LocalDate";
            case "LocalTime":
                return "java.time.LocalTime";
            case "UUID":
                return "java.util.UUID";
            default:
                if (javaType.startsWith("List<")) {
                    return "java.util.List";
                }
                return null;
        }
    }
}

