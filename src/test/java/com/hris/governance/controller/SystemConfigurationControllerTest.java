package com.hris.governance.controller;

import com.hris.governance.entity.SystemConfiguration;
import com.hris.governance.service.SystemConfigurationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SystemConfigurationController.class)
@AutoConfigureMockMvc(addFilters = false)
class SystemConfigurationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SystemConfigurationService service;

    @Autowired
    private ObjectMapper objectMapper;

    private SystemConfiguration sampleConfig() {
        SystemConfiguration c = new SystemConfiguration();
        c.setId(1L);
        c.setSchoolYear("2026-2027");
        c.setGradingQ1(true);
        c.setGradingQ2(true);
        c.setGradingQ3(true);
        c.setGradingQ4(false);
        c.setEnrollmentOpen(true);
        c.setParentPortalEnabled(true);
        c.setMaintenanceMode(false);
        c.setAutoPayrollDeduction(true);
        return c;
    }

    @Test
    void testGetConfigurationFound() throws Exception {
        when(service.getConfiguration(1L)).thenReturn(sampleConfig());

        mockMvc.perform(get("/api/configuration/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.schoolYear").value("2026-2027"))
            .andExpect(jsonPath("$.gradingQ1").value(true));
    }

    @Test
    void testGetConfigurationNotFound() throws Exception {
        when(service.getConfiguration(99L)).thenReturn(null);

        mockMvc.perform(get("/api/configuration/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testCreateConfiguration() throws Exception {
        when(service.saveConfiguration(any(SystemConfiguration.class))).thenReturn(sampleConfig());

        mockMvc.perform(post("/api/configuration")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleConfig())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.schoolYear").value("2026-2027"));
    }

    @Test
    void testUpdateConfigurationFound() throws Exception {
        SystemConfiguration updated = sampleConfig();
        updated.setSchoolYear("2027-2028");
        when(service.getConfiguration(1L)).thenReturn(sampleConfig());
        when(service.updateConfiguration(eq(1L), any(SystemConfiguration.class))).thenReturn(updated);

        mockMvc.perform(put("/api/configuration/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.schoolYear").value("2027-2028"));
    }

}