package com.sms.main.people.controller;

import com.sms.main.people.entity.EmployeeAttendance;
import com.sms.main.people.service.EmployeeAttendanceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeAttendanceController.class)
@AutoConfigureMockMvc(addFilters = false)
public class EmployeeAttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeAttendanceService service;

    @Test
    public void getMyAttendance_forEmployee_returnsOwnPage() throws Exception {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setEmployeeNumber("EMP-007");
        when(service.getAttendanceForEmployee(eq(7L), eq(2026), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(sheet)));

        mockMvc.perform(get("/api/employee-attendance/me")
                        .param("schoolYearStart", "2026")
                        .sessionAttr("userId", 7L)
                        .sessionAttr("isEmployee", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].employeeNumber").value("EMP-007"));
    }

    @Test
    public void getMyAttendance_usesAuthenticatedUserWithoutClientEmployeeFlag() throws Exception {
        when(service.getAttendanceForEmployee(eq(7L), eq(2026), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/employee-attendance/me")
                        .param("schoolYearStart", "2026")
                        .sessionAttr("userId", 7L)
                        .sessionAttr("isEmployee", false))
                .andExpect(status().isOk());

        verify(service).getAttendanceForEmployee(eq(7L), eq(2026), any(PageRequest.class));
    }

    @Test
    public void getMyAttendance_withoutUserIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/employee-attendance/me")
                        .param("schoolYearStart", "2026")
                        .sessionAttr("isEmployee", true))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(service);
    }

    @Test
    public void getEmployeeAttendance_asAdmin_returnsRequestedEmployeesPage() throws Exception {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setEmployeeNumber("EMP-007");
        when(service.getAttendanceForEmployee(eq(7L), eq(2026), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(sheet)));

        mockMvc.perform(get("/api/employee-attendance/employee/7")
                        .param("schoolYearStart", "2026")
                        .sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].employeeNumber").value("EMP-007"));

        verify(service).getAttendanceForEmployee(eq(7L), eq(2026), eq(PageRequest.of(0, 30)));
    }

    @Test
    public void getEmployeeAttendance_asNonHr_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/employee-attendance/employee/7")
                        .param("schoolYearStart", "2026")
                        .sessionAttr("role", "TEACHER"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }

    @Test
    public void getEmployeeAttendance_withInvalidUserId_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/employee-attendance/employee/0")
                        .param("schoolYearStart", "2026")
                        .sessionAttr("role", "ADMIN"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    public void getAllAttendance_asAdmin_seedsMonthAndReturnsPage() throws Exception {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setId(1L);
        sheet.setEmployeeNumber("EMP-001");

        when(service.getAttendance(eq(2026), eq(3), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(sheet)));

        mockMvc.perform(get("/api/employee-attendance")
                        .param("year", "2026")
                        .param("month", "3")
                        .sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].employeeNumber").value("EMP-001"));

        verify(service).ensureMonthlySheets(2026, 3);
        verify(service).getAttendance(eq(2026), eq(3), any(PageRequest.class));
    }

    @Test
    public void getAllAttendance_asNonAdmin_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/employee-attendance")
                        .param("year", "2026")
                        .param("month", "3")
                        .sessionAttr("role", "TEACHER"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }

    @Test
    public void getAttendanceById_asAdmin_returnsEntity() throws Exception {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setId(11L);
        sheet.setEmployeeNumber("EMP-011");

        when(service.getAttendanceById(11L)).thenReturn(sheet);

        mockMvc.perform(get("/api/employee-attendance/11").sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP-011"));

        verify(service).getAttendanceById(11L);
    }

    @Test
    public void getAttendanceById_missing_returnsNotFound() throws Exception {
        when(service.getAttendanceById(404L)).thenThrow(new RuntimeException("Attendance record not found"));

        mockMvc.perform(get("/api/employee-attendance/404").sessionAttr("role", "ADMIN"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void updateAttendance_shouldPartiallyUpdateAndSave() throws Exception {
        EmployeeAttendance existing = new EmployeeAttendance();
        existing.setId(50L);
        existing.setD1("P");
        existing.setD2("P");

        EmployeeAttendance updatedReq = new EmployeeAttendance();
        updatedReq.setD1("A"); // change day 1 to Absent

        EmployeeAttendance saved = new EmployeeAttendance();
        saved.setId(50L);
        saved.setD1("A");
        saved.setD2("P");

        when(service.getAttendanceById(50L)).thenReturn(existing);
        when(service.saveAttendance(any(EmployeeAttendance.class))).thenReturn(saved);

        mockMvc.perform(put("/api/employee-attendance/50")
                        .sessionAttr("role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(50))
                .andExpect(jsonPath("$.d1").value("A"))
                .andExpect(jsonPath("$.d2").value("P"));

        verify(service).getAttendanceById(50L);
        verify(service).saveAttendance(any(EmployeeAttendance.class));
    }

    @Test
    public void updateAttendance_asNonAdmin_returnsForbidden() throws Exception {
        EmployeeAttendance updatedReq = new EmployeeAttendance();
        updatedReq.setD1("A");

        mockMvc.perform(put("/api/employee-attendance/50")
                        .sessionAttr("role", "TEACHER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedReq)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }

    @Test
    public void updateAttendance_missing_returnsNotFound() throws Exception {
        EmployeeAttendance updatedReq = new EmployeeAttendance();
        updatedReq.setD1("A");

        when(service.getAttendanceById(404L)).thenThrow(new RuntimeException("Attendance record not found"));

        mockMvc.perform(put("/api/employee-attendance/404")
                        .sessionAttr("role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedReq)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void deleteAttendance_asAdmin_shouldInvokeService() throws Exception {
        doNothing().when(service).deleteAttendance(77L);

        mockMvc.perform(delete("/api/employee-attendance/77").sessionAttr("role", "ADMIN"))
                .andExpect(status().isOk());

        verify(service).deleteAttendance(77L);
    }

    @Test
    public void deleteAttendance_asNonAdmin_returnsForbidden() throws Exception {
        mockMvc.perform(delete("/api/employee-attendance/77").sessionAttr("role", "TEACHER"))
                .andExpect(status().isForbidden());

        verify(service, never()).deleteAttendance(anyLong());
    }

    @Test
    public void getAllAttendance_asSecretary_isAllowed() throws Exception {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setId(1L);
        sheet.setEmployeeNumber("EMP-001");

        when(service.getAttendance(eq(2026), eq(3), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(sheet)));

        mockMvc.perform(get("/api/employee-attendance")
                        .param("year", "2026")
                        .param("month", "3")
                        .sessionAttr("role", "SECRETARY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].employeeNumber").value("EMP-001"));
    }

    @Test
    public void getAttendanceById_asSecretary_isAllowed() throws Exception {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setId(11L);
        sheet.setEmployeeNumber("EMP-011");

        when(service.getAttendanceById(11L)).thenReturn(sheet);

        mockMvc.perform(get("/api/employee-attendance/11").sessionAttr("role", "SECRETARY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeNumber").value("EMP-011"));
    }

    @Test
    public void updateAttendance_asSecretary_isAllowed() throws Exception {
        EmployeeAttendance existing = new EmployeeAttendance();
        existing.setId(50L);
        existing.setD1("P");

        EmployeeAttendance updatedReq = new EmployeeAttendance();
        updatedReq.setD1("A");

        when(service.getAttendanceById(50L)).thenReturn(existing);
        when(service.saveAttendance(any(EmployeeAttendance.class))).thenReturn(updatedReq);

        mockMvc.perform(put("/api/employee-attendance/50")
                        .sessionAttr("role", "SECRETARY")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedReq)))
                .andExpect(status().isOk());
    }

    @Test
    public void deleteAttendance_asSecretary_isAllowed() throws Exception {
        doNothing().when(service).deleteAttendance(77L);

        mockMvc.perform(delete("/api/employee-attendance/77").sessionAttr("role", "SECRETARY"))
                .andExpect(status().isOk());

        verify(service).deleteAttendance(77L);
    }
}
