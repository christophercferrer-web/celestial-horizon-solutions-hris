package com.hris.people.controller;

import com.hris.people.entity.CreditDebitReference;
import com.hris.people.service.CreditDebitReferenceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CreditDebitReferenceController.class)
@AutoConfigureMockMvc(addFilters = false)
class CreditDebitReferenceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CreditDebitReferenceService service;

    @Autowired
    private ObjectMapper objectMapper;

    private CreditDebitReference sampleReference() {
        CreditDebitReference r = new CreditDebitReference();
        r.setId(1L);
        r.setAccountCode("COMPANY-LOAN");
        r.setAccountName("COMPANY Loan Reference");
        r.setStatus("ACTIVE");
        return r;
    }

    @Test
    void testCreateValid() throws Exception {
        when(service.add(any(CreditDebitReference.class))).thenReturn(sampleReference());

        mockMvc.perform(post("/api/credit-debit-references")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleReference())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accountCode").value("COMPANY-LOAN"));
    }

    @Test
    void testCreateInvalidReturnsBadRequest() throws Exception {
        doThrow(new IllegalArgumentException("Account code is required"))
            .when(service).add(any(CreditDebitReference.class));

        mockMvc.perform(post("/api/credit-debit-references")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreditDebitReference())))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Account code is required"));
    }

    @Test
    void testGetAll() throws Exception {
        Page<CreditDebitReference> page = new PageImpl<>(java.util.List.of(sampleReference()), PageRequest.of(0, 10), 1);
        when(service.findAll(0, 10)).thenReturn(page);

        mockMvc.perform(get("/api/credit-debit-references"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].accountCode").value("COMPANY-LOAN"));
    }

    @Test
    void testGetByIdFound() throws Exception {
        when(service.findById(1L)).thenReturn(java.util.Optional.of(sampleReference()));

        mockMvc.perform(get("/api/credit-debit-references/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testGetByIdNotFound() throws Exception {
        when(service.findById(99L)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/api/credit-debit-references/99"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateValid() throws Exception {
        CreditDebitReference updated = sampleReference();
        updated.setStatus("INACTIVE");
        when(service.update(eq(1L), any(Map.class))).thenReturn(updated);

        mockMvc.perform(put("/api/credit-debit-references/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("status", "INACTIVE"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void testUpdateInvalidReturnsBadRequest() throws Exception {
        doThrow(new IllegalArgumentException("Reference not found"))
            .when(service).update(eq(99L), any(Map.class));

        mockMvc.perform(put("/api/credit-debit-references/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("status", "INACTIVE"))))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testDeleteValid() throws Exception {
        doNothing().when(service).remove(1L);

        mockMvc.perform(delete("/api/credit-debit-references/1"))
            .andExpect(status().isNoContent());
    }

    @Test
    void testDeleteInvalidReturnsBadRequest() throws Exception {
        doThrow(new IllegalArgumentException("Reference not found with id: 99"))
            .when(service).remove(99L);

        mockMvc.perform(delete("/api/credit-debit-references/99"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Reference not found with id: 99"));
    }

}