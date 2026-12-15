package com.sms.main.health.controller;

import com.sms.main.health.entity.MedicalActivity;
import com.sms.main.health.service.MedicalActivityService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MedicalActivityController.class)
@AutoConfigureMockMvc(addFilters = false)
class MedicalActivityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MedicalActivityService service;

    @Test
    void testGetActivitiesByRecord() throws Exception {
        MedicalActivity activity = new MedicalActivity();
        activity.setId(1L);
        activity.setPerformedBy("Nurse A");
        activity.setActivityType("Check-up");
        activity.setActivityDate(LocalDateTime.of(2025, 12, 1, 9, 0));

        when(service.getActivitiesByRecord(10L)).thenReturn(List.of(activity));

        mockMvc.perform(get("/api/medical-activities/record/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].performedBy").value("Nurse A"));
    }

    @Test
    void testCreateActivity() throws Exception {
        MedicalActivity saved = new MedicalActivity();
        saved.setId(2L);
        saved.setPerformedBy("Doctor B");

        when(service.saveActivity(Mockito.any(MedicalActivity.class))).thenReturn(saved);

        mockMvc.perform(post("/api/medical-activities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"performedBy\":\"Doctor B\",\"activityType\":\"Vaccination\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.performedBy").value("Doctor B"));
    }

    @Test
    void testDeleteActivity() throws Exception {
        mockMvc.perform(delete("/api/medical-activities/3"))
                .andExpect(status().isOk());
    }
}
