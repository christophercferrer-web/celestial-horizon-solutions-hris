package com.sms.main.people.controller;

import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.service.EmployeeDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeDetailsService employeeDetailsService;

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

    private EmployeeDetailsDTO sampleDto() {
        EmployeeDetailsDTO dto = new EmployeeDetailsDTO();
        dto.setUserId(10L);
        dto.setEmployeeNumber("EMP-001");
        dto.setFirstName("Maria");
        dto.setLastName("Cruz");
        dto.setFullName("Cruz, Maria");
        dto.setEmail("maria@school.edu");
        return dto;
    }

    @Test
    void testGetEmployeesAdmin() throws Exception {
        Page<EmployeeDetailsDTO> page = new PageImpl<>(List.of(sampleDto()), PageRequest.of(0, 9999), 1);
        when(employeeDetailsService.getEmployees(any(PageRequest.class), any()))
            .thenReturn(page);

        mockMvc.perform(get("/api/employees").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].employeeNumber").value("EMP-001"));
    }

    @Test
    void testGetEmployeesRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/employees").session(teacherSession()))
            .andExpect(status().isForbidden());
    }
}