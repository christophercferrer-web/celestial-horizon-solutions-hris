package com.sms.main.people.controller;

import com.sms.main.people.entity.TrainingRecord;
import com.sms.main.people.service.TrainingRecordService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TrainingRecordController.class)
@AutoConfigureMockMvc(addFilters = false)
class TrainingRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrainingRecordService service;

    @Autowired
    private ObjectMapper objectMapper;

    private MockHttpSession adminSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("role", "ADMIN");
        return session;
    }

    private MockHttpSession teacherSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("role", "TEACHER");
        return session;
    }

    private TrainingRecord sampleRecord() {
        TrainingRecord r = new TrainingRecord();
        r.setId(1L);
        r.setUserId(10L);
        r.setEmployeeNumber("EMP-001");
        r.setEmployeeName("Cruz, Maria");
        r.setTrainingName("First Aid Training");
        r.setTrainingProvider("Red Cross");
        r.setStartDate(LocalDate.of(2026, 1, 10));
        r.setEndDate(LocalDate.of(2026, 1, 12));
        return r;
    }

    @Test
    void testGetAllTrainingRecordsAdmin() throws Exception {
        Page<TrainingRecord> page = new PageImpl<>(java.util.List.of(sampleRecord()), PageRequest.of(0, 20), 1);
        when(service.getAllTrainingRecords(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/training-records").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].trainingName").value("First Aid Training"));
    }

    @Test
    void testGetAllTrainingRecordsRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/training-records").session(teacherSession()))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetTrainingRecordByIdAdmin() throws Exception {
        when(service.getTrainingRecordById(1L)).thenReturn(sampleRecord());

        mockMvc.perform(get("/api/training-records/1").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testCreateTrainingRecordAdmin() throws Exception {
        when(service.saveTrainingRecord(any(TrainingRecord.class))).thenReturn(sampleRecord());

        mockMvc.perform(post("/api/training-records")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRecord())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.trainingName").value("First Aid Training"));
    }

    @Test
    void testCreateTrainingRecordRejectsTeacher() throws Exception {
        mockMvc.perform(post("/api/training-records")
                .session(teacherSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleRecord())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateTrainingRecordAdmin() throws Exception {
        TrainingRecord updated = sampleRecord();
        updated.setTrainingName("Fire Safety");
        when(service.getTrainingRecordById(1L)).thenReturn(sampleRecord());
        when(service.saveTrainingRecord(any(TrainingRecord.class))).thenReturn(updated);

        mockMvc.perform(put("/api/training-records/1")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.trainingName").value("Fire Safety"));
    }

    @Test
    void testDeleteTrainingRecordAdmin() throws Exception {
        mockMvc.perform(delete("/api/training-records/1").session(adminSession()))
            .andExpect(status().isOk());
    }
}