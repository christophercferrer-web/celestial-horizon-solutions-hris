package com.sms.main.people.controller;

import com.sms.main.people.entity.Department;
import com.sms.main.people.service.DepartmentService;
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

@WebMvcTest(DepartmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DepartmentService service;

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

    private Department sampleDepartment() {
        Department d = new Department();
        d.setId(1L);
        d.setDeptCode("ACAD");
        d.setDeptName("Academics");
        d.setIsActive(true);
        return d;
    }

    @Test
    void testGetAllDepartmentsAdmin() throws Exception {
        Page<Department> page = new PageImpl<>(java.util.List.of(sampleDepartment()), PageRequest.of(0, 20), 1);
        when(service.getAllDepartments(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/departments").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].deptCode").value("ACAD"));
    }

    @Test
    void testGetAllDepartmentsRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/departments").session(teacherSession()))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetDepartmentByIdAdmin() throws Exception {
        when(service.getDepartmentById(1L)).thenReturn(sampleDepartment());

        mockMvc.perform(get("/api/departments/1").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.deptName").value("Academics"));
    }

    @Test
    void testCreateDepartmentAdmin() throws Exception {
        when(service.saveDepartment(any(Department.class))).thenReturn(sampleDepartment());

        mockMvc.perform(post("/api/departments")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleDepartment())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.deptCode").value("ACAD"));
    }

    @Test
    void testCreateDepartmentRejectsTeacher() throws Exception {
        mockMvc.perform(post("/api/departments")
                .session(teacherSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleDepartment())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateDepartmentAdmin() throws Exception {
        Department updated = sampleDepartment();
        updated.setDeptName("Student Affairs");
        when(service.getDepartmentById(1L)).thenReturn(sampleDepartment());
        when(service.saveDepartment(any(Department.class))).thenReturn(updated);

        mockMvc.perform(put("/api/departments/1")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.deptName").value("Student Affairs"));
    }

    @Test
    void testDeleteDepartmentAdmin() throws Exception {
        mockMvc.perform(delete("/api/departments/1").session(adminSession()))
            .andExpect(status().isOk());
    }
}