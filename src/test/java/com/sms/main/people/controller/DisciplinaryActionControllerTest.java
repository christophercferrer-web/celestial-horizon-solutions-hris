package com.sms.main.people.controller;

import com.sms.main.people.entity.DisciplinaryAction;
import com.sms.main.people.service.DisciplinaryActionService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DisciplinaryActionController.class)
@AutoConfigureMockMvc(addFilters = false)
class DisciplinaryActionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DisciplinaryActionService service;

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

    private DisciplinaryAction sampleAction() {
        DisciplinaryAction a = new DisciplinaryAction();
        a.setId(1L);
        a.setUserId(10L);
        a.setEmployeeNumber("EMP-001");
        a.setEmployeeName("Cruz, Maria");
        a.setActionType("Written Warning");
        a.setActionDate(LocalDate.of(2026, 1, 15));
        a.setReason("Repeated tardiness");
        return a;
    }

    @Test
    void testGetAllDisciplinaryActionsAdmin() throws Exception {
        Page<DisciplinaryAction> page = new PageImpl<>(java.util.List.of(sampleAction()), PageRequest.of(0, 20), 1);
        when(service.getAllDisciplinaryActions(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/disciplinary-actions").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].actionType").value("Written Warning"));
    }

    @Test
    void testGetAllDisciplinaryActionsRejectsTeacher() throws Exception {
        mockMvc.perform(get("/api/disciplinary-actions").session(teacherSession()))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetDisciplinaryActionByIdAdmin() throws Exception {
        when(service.getDisciplinaryActionById(1L)).thenReturn(sampleAction());

        mockMvc.perform(get("/api/disciplinary-actions/1").session(adminSession()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.employeeNumber").value("EMP-001"));
    }

    @Test
    void testCreateDisciplinaryActionAdmin() throws Exception {
        when(service.saveDisciplinaryAction(any(DisciplinaryAction.class))).thenReturn(sampleAction());

        mockMvc.perform(post("/api/disciplinary-actions")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleAction())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.actionType").value("Written Warning"));
    }

    @Test
    void testCreateDisciplinaryActionRejectsTeacher() throws Exception {
        mockMvc.perform(post("/api/disciplinary-actions")
                .session(teacherSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleAction())))
            .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateDisciplinaryActionAdmin() throws Exception {
        DisciplinaryAction updated = sampleAction();
        updated.setActionType("Suspension");
        when(service.getDisciplinaryActionById(1L)).thenReturn(sampleAction());
        when(service.saveDisciplinaryAction(any(DisciplinaryAction.class))).thenReturn(updated);

        mockMvc.perform(put("/api/disciplinary-actions/1")
                .session(adminSession())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updated)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.actionType").value("Suspension"));
    }

    @Test
    void testDeleteDisciplinaryActionAdmin() throws Exception {
        mockMvc.perform(delete("/api/disciplinary-actions/1").session(adminSession()))
            .andExpect(status().isOk());
    }
}