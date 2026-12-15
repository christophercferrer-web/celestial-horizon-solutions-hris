package com.sms.main.people.controller;

import com.sms.main.people.entity.LeaveType;
import com.sms.main.people.service.LeaveTypeService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LeaveTypeController.class)
@AutoConfigureMockMvc(addFilters = false)
class LeaveTypeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LeaveTypeService service;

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

    private LeaveType sampleLeaveType() {
        LeaveType lt = new LeaveType();
        lt.setId(1L);
        lt.setLeaveType("SICK");
        lt.setDescription("Sick Leave");
        lt.setAnnualCredits(10);
        lt.setIsActive(true);
        return lt;
    }

    @Test
    void testGetAllLeaveTypesAdmin() throws Exception {
        Page<LeaveType> page = new PageImpl<>(java.util.List.of(sampleLeaveType()), PageRequest.of(0, 20), 1);
        when(service.getAllLeaveTypes(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/leave-types").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].leaveType").value("SICK"));
    }

    @Test
    void testGetAllLeaveTypesRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/leave-types").session(teacherSession()))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetLeaveTypeByIdAdmin() throws Exception {
        when(service.getLeaveTypeById(1L)).thenReturn(sampleLeaveType());

        mockMvc.perform(get("/api/leave-types/1").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.leaveType").value("SICK"));
    }

    @Test
    void testGetLeaveTypeByIdRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/leave-types/1").session(teacherSession()))
            .andExpect(status().isForbidden());
    }

    @Test
    void testCreateLeaveTypeAdmin() throws Exception {
        when(service.saveLeaveType(any(LeaveType.class))).thenReturn(sampleLeaveType());

        mockMvc.perform(post("/api/leave-types")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleLeaveType())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.leaveType").value("SICK"));
    }

    @Test
    void testCreateLeaveTypeRejectsTeacher() throws Exception {
        mockMvc.perform(post("/api/leave-types")
                .session(teacherSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleLeaveType())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateLeaveTypeAdmin() throws Exception {
        LeaveType updated = sampleLeaveType();
        updated.setAnnualCredits(15);
        when(service.getLeaveTypeById(1L)).thenReturn(sampleLeaveType());
        when(service.saveLeaveType(any(LeaveType.class))).thenReturn(updated);

        mockMvc.perform(put("/api/leave-types/1")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.annualCredits").value(15));
    }

    @Test
    void testUpdateLeaveTypeRejectsTeacher() throws Exception {
        mockMvc.perform(put("/api/leave-types/1")
                .session(teacherSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleLeaveType())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testDeleteLeaveTypeAdmin() throws Exception {
        mockMvc.perform(delete("/api/leave-types/1").session(adminSession()))
            .andExpect(status().isOk());
    }

    @Test
    void testDeleteLeaveTypeRejectsTeacher() throws Exception {
        mockMvc.perform(delete("/api/leave-types/1").session(teacherSession()))
            .andExpect(status().isForbidden());
    }
}