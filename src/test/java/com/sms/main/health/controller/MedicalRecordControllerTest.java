package com.sms.main.health.controller;

import com.sms.main.health.entity.MedicalRecord;
import com.sms.main.health.service.MedicalRecordService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MedicalRecordController.class)
@AutoConfigureMockMvc(addFilters = false)
public class MedicalRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MedicalRecordService service;

    @Test
    public void createInitialMedicalRecord_shouldReturnCreatedRecord() throws Exception {
        MedicalRecord rec = new MedicalRecord();
        rec.setId(1L);
        rec.setStudentNumber("S-100");
        rec.setBloodType("O+");

        when(service.createInitialRecord("S-100")).thenReturn(rec);

        mockMvc.perform(post("/api/medical-records/student/S-100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNumber").value("S-100"))
                .andExpect(jsonPath("$.bloodType").value("O+"));
    }

    @Test
    public void getMedicalRecordByStudentNumber_shouldReturnRecord() throws Exception {
        MedicalRecord rec = new MedicalRecord();
        rec.setId(2L);
        rec.setStudentNumber("S-200");
        rec.setBloodType("A-");

        when(service.getByStudentNumber("S-200")).thenReturn(rec);

        mockMvc.perform(get("/api/medical-records/student/S-200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.bloodType").value("A-"));
    }

    @Test
    public void updateMedicalRecordByStudentNumber_shouldReturnUpdated() throws Exception {
        MedicalRecord updated = new MedicalRecord();
        updated.setId(3L);
        updated.setStudentNumber("S-300");
        updated.setBloodType("B+");
        updated.setPresentIllness("Cold");

        when(service.updateByStudentNumber(eq("S-300"), any(MedicalRecord.class))).thenReturn(updated);

        String payload = objectMapper.writeValueAsString(updated);

        mockMvc.perform(put("/api/medical-records/student/S-300")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentNumber").value("S-300"))
                .andExpect(jsonPath("$.presentIllness").value("Cold"));
    }
}
