package com.eventregistry.generator;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonSchemaParserTest {
    
    private JsonSchemaParser parser;
    
    @BeforeEach
    void setUp() {
        parser = new JsonSchemaParser(new ObjectMapper());
    }
    
    @Test
    void testParseSimpleSchema() {
        String schema = """
            {
                "type": "object",
                "properties": {
                    "name": {
                        "type": "string",
                        "description": "User name"
                    },
                    "age": {
                        "type": "integer"
                    }
                },
                "required": ["name"]
            }
            """;
        
        JsonSchemaParser.ParsedSchema parsed = parser.parse(schema);
        
        assertNotNull(parsed);
        assertEquals("object", parsed.getType());
        assertEquals(2, parsed.getProperties().size());
        assertTrue(parsed.getRequired().contains("name"));
        assertFalse(parsed.getRequired().contains("age"));
    }
    
    @Test
    void testParseSchemaWithEnum() {
        String schema = """
            {
                "type": "object",
                "properties": {
                    "status": {
                        "type": "string",
                        "enum": ["ACTIVE", "INACTIVE", "PENDING"]
                    }
                }
            }
            """;
        
        JsonSchemaParser.ParsedSchema parsed = parser.parse(schema);
        JsonSchemaParser.PropertyDefinition statusProp = parsed.getProperties().get("status");
        
        assertNotNull(statusProp);
        assertEquals(3, statusProp.getEnumValues().size());
        assertTrue(statusProp.getEnumValues().contains("ACTIVE"));
    }
    
    @Test
    void testParseSchemaWithFormat() {
        String schema = """
            {
                "type": "object",
                "properties": {
                    "createdAt": {
                        "type": "string",
                        "format": "date-time"
                    }
                }
            }
            """;
        
        JsonSchemaParser.ParsedSchema parsed = parser.parse(schema);
        JsonSchemaParser.PropertyDefinition prop = parsed.getProperties().get("createdAt");
        
        assertNotNull(prop);
        assertEquals("date-time", prop.getFormat());
    }
}

