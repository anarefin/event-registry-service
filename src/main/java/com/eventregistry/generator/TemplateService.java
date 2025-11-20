package com.eventregistry.generator;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

@Service
@Slf4j
public class TemplateService {
    
    private final Configuration freemarkerConfig;
    
    public TemplateService(Configuration freemarkerConfig) {
        this.freemarkerConfig = freemarkerConfig;
        this.freemarkerConfig.setClassForTemplateLoading(this.getClass(), "/templates");
    }
    
    public String processTemplate(String templateName, Map<String, Object> dataModel) {
        try {
            Template template = freemarkerConfig.getTemplate(templateName);
            StringWriter writer = new StringWriter();
            template.process(dataModel, writer);
            return writer.toString();
        } catch (IOException | TemplateException e) {
            log.error("Failed to process template: {}", templateName, e);
            throw new RuntimeException("Failed to process template: " + templateName, e);
        }
    }
}

