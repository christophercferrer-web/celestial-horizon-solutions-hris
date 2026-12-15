package com.sms.main.people.controller;

import com.sms.main.people.entity.PerformanceEvaluation;
import com.sms.main.people.service.PerformanceEvaluationService;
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

@WebMvcTest(PerformanceEvaluationController.class)
@AutoConfigureMockMvc(addFilters = false)
class PerformanceEvaluationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PerformanceEvaluationService service;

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

    private PerformanceEvaluation sampleEvaluation() {
        PerformanceEvaluation e = new PerformanceEvaluation();
        e.setId(1L);
        e.setUserId(10L);
        e.setEmployeeNumber("EMP-001");
        e.setEmployeeName("Cruz, Maria");
        e.setReviewPeriod("2026 Q1");
        e.setReviewDate(LocalDate.of(2026, 3, 31));
        e.setReviewer("Principal");
        e.setRating("Exceeds Expectations");
        return e;
    }

    @Test
    void testGetAllEvaluationsAdmin() throws Exception {
        Page<PerformanceEvaluation> page = new PageImpl<>(java.util.List.of(sampleEvaluation()), PageRequest.of(0, 20), 1);
        when(service.getAllEvaluations(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/performance-evaluations").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].rating").value("Exceeds Expectations"));
    }

    @Test
    void testGetAllEvaluationsRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/performance-evaluations").session(teacherSession()))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetEvaluationByIdAdmin() throws Exception {
        when(service.getEvaluationById(1L)).thenReturn(sampleEvaluation());

        mockMvc.perform(get("/api/performance-evaluations/1").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testCreateEvaluationAdmin() throws Exception {
        when(service.saveEvaluation(any(PerformanceEvaluation.class))).thenReturn(sampleEvaluation());

        mockMvc.perform(post("/api/performance-evaluations")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleEvaluation())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rating").value("Exceeds Expectations"));
    }

    @Test
    void testCreateEvaluationRejectsTeacher() throws Exception {
        mockMvc.perform(post("/api/performance-evaluations")
                .session(teacherSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleEvaluation())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateEvaluationAdmin() throws Exception {
        PerformanceEvaluation updated = sampleEvaluation();
        updated.setRating("Meets Expectations");
        when(service.getEvaluationById(1L)).thenReturn(sampleEvaluation());
        when(service.saveEvaluation(any(PerformanceEvaluation.class))).thenReturn(updated);

        mockMvc.perform(put("/api/performance-evaluations/1")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rating").value("Meets Expectations"));
    }

    @Test
    void testDeleteEvaluationAdmin() throws Exception {
        mockMvc.perform(delete("/api/performance-evaluations/1").session(adminSession()))
            .andExpect(status().isOk());
    }
}