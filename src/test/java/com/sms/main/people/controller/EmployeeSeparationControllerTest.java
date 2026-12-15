package com.sms.main.people.controller;

import com.sms.main.people.entity.EmployeeSeparation;
import com.sms.main.people.service.EmployeeSeparationService;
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

@WebMvcTest(EmployeeSeparationController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeSeparationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeSeparationService service;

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

    private EmployeeSeparation sampleSeparation() {
        EmployeeSeparation s = new EmployeeSeparation();
        s.setId(1L);
        s.setUserId(10L);
        s.setEmployeeNumber("EMP-001");
        s.setEmployeeName("Cruz, Maria");
        s.setSeparationType("Resignation");
        s.setEffectiveDate(LocalDate.of(2026, 6, 30));
        s.setReason("Personal reasons");
        return s;
    }

    @Test
    void testGetAllSeparationsAdmin() throws Exception {
        Page<EmployeeSeparation> page = new PageImpl<>(java.util.List.of(sampleSeparation()), PageRequest.of(0, 20), 1);
        when(service.getAllSeparations(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/employee-separations").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].separationType").value("Resignation"));
    }

    @Test
    void testGetAllSeparationsRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/employee-separations").session(teacherSession()))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetSeparationByIdAdmin() throws Exception {
        when(service.getSeparationById(1L)).thenReturn(sampleSeparation());

        mockMvc.perform(get("/api/employee-separations/1").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testCreateSeparationAdmin() throws Exception {
        when(service.saveSeparation(any(EmployeeSeparation.class))).thenReturn(sampleSeparation());

        mockMvc.perform(post("/api/employee-separations")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleSeparation())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.separationType").value("Resignation"));
    }

    @Test
    void testCreateSeparationRejectsTeacher() throws Exception {
        mockMvc.perform(post("/api/employee-separations")
                .session(teacherSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleSeparation())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateSeparationAdmin() throws Exception {
        EmployeeSeparation updated = sampleSeparation();
        updated.setSeparationType("Retirement");
        when(service.getSeparationById(1L)).thenReturn(sampleSeparation());
        when(service.saveSeparation(any(EmployeeSeparation.class))).thenReturn(updated);

        mockMvc.perform(put("/api/employee-separations/1")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.separationType").value("Retirement"));
    }

    @Test
    void testDeleteSeparationAdmin() throws Exception {
        mockMvc.perform(delete("/api/employee-separations/1").session(adminSession()))
            .andExpect(status().isOk());
    }
}