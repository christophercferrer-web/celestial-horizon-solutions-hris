package com.sms.main.people.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.main.people.dto.DailyEmployeeMinutesUpdateRequest;
import com.sms.main.people.entity.EmployeeLate;
import com.sms.main.people.service.EmployeeLateService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeLateController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeLateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeLateService service;

    @Test
    void secretaryCanLoadLateRecords() throws Exception {
        EmployeeLate record = new EmployeeLate();
        record.setId(5L);
        record.setUserId(12L);
        record.setD1(15);
        when(service.getMonthlyRecords(2026, 11)).thenReturn(List.of(record));

        mockMvc.perform(get("/api/late")
                        .param("date", "2026-11-01")
                        .sessionAttr("role", "SECRETARY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].d1").value(15));

        verify(service).getMonthlyRecords(2026, 11);
    }

    @Test
    void financeCanSaveLateMinutes() throws Exception {
        EmployeeLate record = new EmployeeLate();
        record.setId(8L);
        record.setUserId(12L);
        record.setYear(2026);
        record.setMonth(11);
        record.setD6(30);
        when(service.updateMinutes(any())).thenReturn(record);

        mockMvc.perform(post("/api/late")
                        .sessionAttr("role", "FINANCE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new DailyEmployeeMinutesUpdateRequest(
                                        12L, LocalDate.of(2026, 11, 6), "d6", 30))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.d6").value(30));

        verify(service).updateMinutes(any(DailyEmployeeMinutesUpdateRequest.class));
    }

    @Test
    void nonHrRoleCannotSaveLateMinutes() throws Exception {
        mockMvc.perform(post("/api/late")
                        .sessionAttr("role", "TEACHER")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":12,\"date\":\"2026-11-06\",\"day\":\"d6\",\"minutes\":30}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(service);
    }
}
