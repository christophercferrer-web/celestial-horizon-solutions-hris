package com.hris.config;

import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;

import static org.junit.jupiter.api.Assertions.*;

class WebConfigTest {

    @Test
    void testWebConfigInstantiation() {
        WebConfig config = new WebConfig();
        assertNotNull(config);
    }

    @Test
    void testHasConfigurationAnnotation() {
        Annotation configuration = WebConfig.class.getAnnotation(org.springframework.context.annotation.Configuration.class);
        assertNotNull(configuration);
    }

    @Test
    void testHasEnableSpringDataWebSupportAnnotation() {
        Annotation enable = WebConfig.class.getAnnotation(org.springframework.data.web.config.EnableSpringDataWebSupport.class);
        assertNotNull(enable);
    }
}
