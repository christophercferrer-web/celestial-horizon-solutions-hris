package com.sms.main.people.controller;

import com.sms.main.governance.entity.User;
import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.service.EmployeeDetailsService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeDetailsController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeDetailsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeDetailsService employeeDetailsService;

    private EmployeeDetailsDTO sampleDto() {
        User user = new User();
        user.setId(1L);
        user.setFirstName("Jane");
        user.setLastName("Doe");
        user.setEmployeeNumber("EMP-001");
        return new EmployeeDetailsDTO(user, null);
    }

    @Test
    void testGetEmployees() throws Exception {
        when(employeeDetailsService.getAllEmployees(any())).thenReturn(List.of(sampleDto()));

        mockMvc.perform(get("/api/employee-details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeNumber").value("EMP-001"))
                .andExpect(jsonPath("$[0].fullName").value("Doe, Jane"));
    }

    @Test
    void testGetEmployeesWithSearch() throws Exception {
        when(employeeDetailsService.getAllEmployees("cruz")).thenReturn(List.of(sampleDto()));

        mockMvc.perform(get("/api/employee-details").param("search", "cruz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void testGetEmployeeById() throws Exception {
        when(employeeDetailsService.getEmployee(1L)).thenReturn(Optional.of(sampleDto()));

        mockMvc.perform(get("/api/employee-details/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    void testGetEmployeeByIdNotFound() throws Exception {
        when(employeeDetailsService.getEmployee(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/employee-details/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpsertEmployeeDetails() throws Exception {
        when(employeeDetailsService.upsertDetails(eq(1L), Mockito.any()))
                .thenReturn(Optional.of(sampleDto()));

        mockMvc.perform(put("/api/employee-details/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sssNumber\":\"12-345678901-2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testUpsertEmployeeDetailsUnknownUser() throws Exception {
        when(employeeDetailsService.upsertDetails(eq(5L), Mockito.any()))
                .thenReturn(Optional.empty());

        mockMvc.perform(put("/api/employee-details/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAddableEmployees() throws Exception {
        when(employeeDetailsService.getAddableEmployees()).thenReturn(List.of(sampleDto()));

        mockMvc.perform(get("/api/employee-details/addable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeNumber").value("EMP-001"));
    }

    @Test
    void testAddEmployees() throws Exception {
        when(employeeDetailsService.addEmployees(any())).thenReturn(List.of(sampleDto()));

        mockMvc.perform(post("/api/employee-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userIds\":[1,2]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(1));
    }

    @Test
    void testGetMyDetails() throws Exception {
        when(employeeDetailsService.getEmployee(7L)).thenReturn(Optional.of(sampleDto()));

        mockMvc.perform(get("/api/employee-details/me")
                        .sessionAttr("userId", 7L)
                        .sessionAttr("role", "TEACHER")
                        .sessionAttr("isEmployee", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testGetMyDetailsNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/employee-details/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetMyDetailsNonEmployeeForbidden() throws Exception {
        mockMvc.perform(get("/api/employee-details/me")
                        .sessionAttr("userId", 9L)
                        .sessionAttr("role", "GUARDIAN"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateMyDetails() throws Exception {
        when(employeeDetailsService.updateOwnDetails(eq(7L), Mockito.any())).thenReturn(sampleDto());

        mockMvc.perform(put("/api/employee-details/me")
                        .sessionAttr("userId", 7L)
                        .sessionAttr("role", "TEACHER")
                        .sessionAttr("isEmployee", true)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phone\":\"09170000000\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testUpdateMyDetailsNotLoggedIn() throws Exception {
        mockMvc.perform(put("/api/employee-details/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testUpdateMyDetailsNonEmployeeForbidden() throws Exception {
        mockMvc.perform(put("/api/employee-details/me")
                        .sessionAttr("userId", 9L)
                        .sessionAttr("role", "GUARDIAN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateMyDetailsUserNotFound() throws Exception {
        when(employeeDetailsService.updateOwnDetails(eq(7L), Mockito.any())).thenReturn(null);

        mockMvc.perform(put("/api/employee-details/me")
                        .sessionAttr("userId", 7L)
                        .sessionAttr("isEmployee", true)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }
}
