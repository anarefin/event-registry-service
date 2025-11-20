package com.eventregistry.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JavaTypeMapperTest {
    
    private JavaTypeMapper mapper;
    
    @BeforeEach
    void setUp() {
        mapper = new JavaTypeMapper();
    }
    
    @Test
    void testMapStringType() {
        JsonSchemaParser.PropertyDefinition prop = new JsonSchemaParser.PropertyDefinition();
        prop.setType("string");
        
        String javaType = mapper.mapType(prop, true);
        assertEquals("String", javaType);
    }
    
    @Test
    void testMapIntegerType() {
        JsonSchemaParser.PropertyDefinition prop = new JsonSchemaParser.PropertyDefinition();
        prop.setType("integer");
        
        String javaType = mapper.mapType(prop, true);
        assertEquals("Long", javaType);
    }
    
    @Test
    void testMapNumberType() {
        JsonSchemaParser.PropertyDefinition prop = new JsonSchemaParser.PropertyDefinition();
        prop.setType("number");
        
        String javaType = mapper.mapType(prop, true);
        assertEquals("Double", javaType);
    }
    
    @Test
    void testMapArrayType() {
        JsonSchemaParser.PropertyDefinition items = new JsonSchemaParser.PropertyDefinition();
        items.setType("string");
        
        JsonSchemaParser.PropertyDefinition prop = new JsonSchemaParser.PropertyDefinition();
        prop.setType("array");
        prop.setItems(items);
        
        String javaType = mapper.mapType(prop, true);
        assertEquals("List<String>", javaType);
    }
    
    @Test
    void testMapDateTimeFormat() {
        JsonSchemaParser.PropertyDefinition prop = new JsonSchemaParser.PropertyDefinition();
        prop.setType("string");
        prop.setFormat("date-time");
        
        String javaType = mapper.mapType(prop, true);
        assertEquals("LocalDateTime", javaType);
    }
    
    @Test
    void testMapDateFormat() {
        JsonSchemaParser.PropertyDefinition prop = new JsonSchemaParser.PropertyDefinition();
        prop.setType("string");
        prop.setFormat("date");
        
        String javaType = mapper.mapType(prop, true);
        assertEquals("LocalDate", javaType);
    }
    
    @Test
    void testGetImportForLocalDateTime() {
        String importPath = mapper.getImportForType("LocalDateTime");
        assertEquals("java.time.LocalDateTime", importPath);
    }
    
    @Test
    void testGetImportForList() {
        String importPath = mapper.getImportForType("List<String>");
        assertEquals("java.util.List", importPath);
    }
}

