package com.sms.main.people.controller;

import com.sms.main.people.entity.JobPosition;
import com.sms.main.people.service.JobPositionService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobPositionController.class)
@AutoConfigureMockMvc(addFilters = false)
class JobPositionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobPositionService service;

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

    private JobPosition sampleJobPosition() {
        JobPosition jp = new JobPosition();
        jp.setId(1L);
        jp.setPositionCode("TEACH");
        jp.setPositionTitle("Teacher");
        jp.setIsActive(true);
        return jp;
    }

    @Test
    void testGetAllJobPositionsAdmin() throws Exception {
        Page<JobPosition> page = new PageImpl<>(java.util.List.of(sampleJobPosition()), PageRequest.of(0, 20), 1);
        when(service.getAllJobPositions(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/job-positions").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].positionCode").value("TEACH"));
    }

    @Test
    void testGetAllJobPositionsRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/job-positions").session(teacherSession()))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetJobPositionByIdAdmin() throws Exception {
        when(service.getJobPositionById(1L)).thenReturn(sampleJobPosition());

        mockMvc.perform(get("/api/job-positions/1").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.positionTitle").value("Teacher"));
    }

    @Test
    void testCreateJobPositionAdmin() throws Exception {
        when(service.saveJobPosition(any(JobPosition.class))).thenReturn(sampleJobPosition());

        mockMvc.perform(post("/api/job-positions")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleJobPosition())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.positionCode").value("TEACH"));
    }

    @Test
    void testCreateJobPositionRejectsTeacher() throws Exception {
        mockMvc.perform(post("/api/job-positions")
                .session(teacherSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleJobPosition())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateJobPositionAdmin() throws Exception {
        JobPosition updated = sampleJobPosition();
        updated.setPositionTitle("Senior Teacher");
        when(service.getJobPositionById(1L)).thenReturn(sampleJobPosition());
        when(service.saveJobPosition(any(JobPosition.class))).thenReturn(updated);

        mockMvc.perform(put("/api/job-positions/1")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.positionTitle").value("Senior Teacher"));
    }

    @Test
    void testDeleteJobPositionAdmin() throws Exception {
        mockMvc.perform(delete("/api/job-positions/1").session(adminSession()))
            .andExpect(status().isOk());
    }
}