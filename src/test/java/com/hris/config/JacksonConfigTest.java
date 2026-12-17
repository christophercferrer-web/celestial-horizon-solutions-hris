package com.hris.config;

import com.fasterxml.jackson.databind.Module;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JacksonConfigTest {

    @Test
    void testHibernateModuleBean() {
        JacksonConfig config = new JacksonConfig();
        Module module = config.hibernateModule();

        assertNotNull(module);
        assertEquals("Hibernate5JakartaModule", module.getClass().getSimpleName());
    }
}
