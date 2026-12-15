package com.sms.main.people.controller;

import com.sms.main.people.entity.Leave;
import com.sms.main.people.service.LeaveService;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.List;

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
@WebMvcTest(LeaveController.class)
@AutoConfigureMockMvc(addFilters = false)
class LeaveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LeaveService service;

    @Autowired
    private ObjectMapper objectMapper;

    private MockHttpSession mockAdminSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("role", "ADMIN");
        return session;
    }

    private MockHttpSession mockNonAdminSession() {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("role", "TEACHER");
        return session;
    }

    private Leave sampleLeave() {
        Leave leave = new Leave();
        leave.setId(1L);
        leave.setUserId(10L);
        leave.setEmployeeNumber("EMP-001");
        leave.setEmployeeName("Cruz, Maria");
        leave.setLeaveType("SICK");
        leave.setStartDate(LocalDate.of(2026, 1, 15));
        leave.setEndDate(LocalDate.of(2026, 1, 16));
        leave.setReason("Flu");
        leave.setStatus("PENDING");
        return leave;
    }

    @Test
    void testGetAllLeavesReturnsPage() throws Exception {
        Page<Leave> page = new PageImpl<>(List.of(sampleLeave()), PageRequest.of(0, 20), 1);
        when(service.getAllLeaves(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/leaves").sessionAttr("role", "ADMIN"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.content[0].employeeNumber").value("EMP-001"))
            .andExpect(jsonPath("$.content[0].status").value("PENDING"));
    }

    @Test
    void testGetAllLeavesRejectsNonAdmin() throws Exception {
        mockMvc.perform(get("/api/leaves").sessionAttr("role", "TEACHER"))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetAllLeavesAllowsSecretary() throws Exception {
        Page<Leave> page = new PageImpl<>(List.of(sampleLeave()), PageRequest.of(0, 20), 1);
        when(service.getAllLeaves(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/leaves").sessionAttr("role", "SECRETARY"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void testCreateLeaveAllowsSecretary() throws Exception {
        Leave created = sampleLeave();
        when(service.createLeave(any(Leave.class))).thenReturn(created);

        mockMvc.perform(post("/api/leaves")
                .sessionAttr("role", "SECRETARY")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(created)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testUpdateLeaveAllowsSecretary() throws Exception {
        Leave updated = sampleLeave();
        updated.setStatus("APPROVED");
        when(service.updateLeave(eq(1L), any(Leave.class))).thenReturn(updated);

        mockMvc.perform(put("/api/leaves/1")
                .sessionAttr("role", "SECRETARY")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void testDeleteLeaveAllowsSecretary() throws Exception {
        mockMvc.perform(delete("/api/leaves/1").sessionAttr("role", "SECRETARY"))
            .andExpect(status().isOk());
    }


    @Test
    void testGetLeaveById() throws Exception {
        when(service.getLeaveById(1L)).thenReturn(sampleLeave());

        mockMvc.perform(get("/api/leaves/1").sessionAttr("role", "ADMIN"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testGetLeaveByIdNotFound() throws Exception {
        when(service.getLeaveById(99L))
            .thenThrow(new RuntimeException("Leave record not found"));

        mockMvc.perform(get("/api/leaves/99").sessionAttr("role", "ADMIN"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testCreateLeave() throws Exception {
        Leave created = sampleLeave();
        when(service.createLeave(any(Leave.class))).thenReturn(created);

        mockMvc.perform(post("/api/leaves")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(created)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testCreateLeaveRejectsNonAdmin() throws Exception {
        mockMvc.perform(post("/api/leaves")
                .sessionAttr("role", "TEACHER")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleLeave())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateLeave() throws Exception {
        Leave updated = sampleLeave();
        updated.setStatus("APPROVED");
        when(service.updateLeave(eq(1L), any(Leave.class))).thenReturn(updated);

        mockMvc.perform(put("/api/leaves/1")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void testUpdateLeaveNotFound() throws Exception {
        when(service.updateLeave(eq(99L), any(Leave.class)))
            .thenThrow(new RuntimeException("Leave record not found"));

        mockMvc.perform(put("/api/leaves/99")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleLeave())))
            .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteLeave() throws Exception {
        mockMvc.perform(delete("/api/leaves/1").sessionAttr("role", "ADMIN"))
            .andExpect(status().isOk());
    }
}
