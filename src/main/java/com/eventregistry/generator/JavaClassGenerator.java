package com.eventregistry.generator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class JavaClassGenerator {
    
    private final JavaTypeMapper typeMapper;
    
    public JavaClassDefinition generateClassDefinition(String className, JsonSchemaParser.ParsedSchema schema) {
        log.info("Generating Java class definition for: {}", className);
        
        JavaClassDefinition classDef = new JavaClassDefinition();
        classDef.setClassName(className);
        classDef.setDescription(schema.getDescription());
        
        List<FieldDefinition> fields = new ArrayList<>();
        Set<String> imports = new TreeSet<>();
        
        // Always add Jackson imports
        imports.add("com.fasterxml.jackson.annotation.JsonProperty");
        imports.add("lombok.Data");
        imports.add("lombok.NoArgsConstructor");
        imports.add("lombok.AllArgsConstructor");
        imports.add("lombok.Builder");
        
        if (schema.getProperties() != null) {
            for (Map.Entry<String, JsonSchemaParser.PropertyDefinition> entry : schema.getProperties().entrySet()) {
                String fieldName = entry.getKey();
                JsonSchemaParser.PropertyDefinition property = entry.getValue();
                boolean isRequired = schema.getRequired() != null && schema.getRequired().contains(fieldName);
                
                FieldDefinition field = new FieldDefinition();
                field.setName(fieldName);
                field.setType(typeMapper.mapType(property, isRequired));
                field.setDescription(property.getDescription());
                field.setRequired(isRequired);
                
                // Handle nested objects - use Map for now
                if ("object".equals(property.getType())) {
                    if (property.getNestedProperties() != null && !property.getNestedProperties().isEmpty()) {
                        // Use Map for nested objects
                        field.setType("Map<String, Object>");
                        imports.add("java.util.Map");
                    } else {
                        // Generic object without schema
                        field.setType("Object");
                    }
                }
                
                // Handle enums
                if (property.getEnumValues() != null && !property.getEnumValues().isEmpty()) {
                    String enumTypeName = capitalize(fieldName);
                    field.setType(enumTypeName);
                    field.setEnumValues(property.getEnumValues());
                }
                
                // Handle format-based types
                if (property.getFormat() != null) {
                    String importPath = typeMapper.getImportForType(field.getType());
                    if (importPath != null) {
                        imports.add(importPath);
                    }
                    
                    if ("date-time".equals(property.getFormat()) || "date".equals(property.getFormat())) {
                        imports.add("com.fasterxml.jackson.annotation.JsonFormat");
                        field.setFormat(property.getFormat());
                    }
                }
                
                // Handle List types
                if (field.getType().startsWith("List<")) {
                    imports.add("java.util.List");
                }
                
                fields.add(field);
            }
        }
        
        classDef.setFields(fields);
        classDef.setImports(new ArrayList<>(imports));
        
        return classDef;
    }
    
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
    
    public static class JavaClassDefinition {
        private String className;
        private String description;
        private String packageName;
        private List<String> imports;
        private List<FieldDefinition> fields;
        
        // Getters and setters
        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getPackageName() { return packageName; }
        public void setPackageName(String packageName) { this.packageName = packageName; }
        
        public List<String> getImports() { return imports; }
        public void setImports(List<String> imports) { this.imports = imports; }
        
        public List<FieldDefinition> getFields() { return fields; }
        public void setFields(List<FieldDefinition> fields) { this.fields = fields; }
    }
    
    public static class FieldDefinition {
        private String name;
        private String type;
        private String description;
        private boolean required;
        private String format;
        private List<String> enumValues;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public boolean isRequired() { return required; }
        public void setRequired(boolean required) { this.required = required; }
        
        public String getFormat() { return format; }
        public void setFormat(String format) { this.format = format; }
        
        public List<String> getEnumValues() { return enumValues; }
        public void setEnumValues(List<String> enumValues) { this.enumValues = enumValues; }
    }
}

