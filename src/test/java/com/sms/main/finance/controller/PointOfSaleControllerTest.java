package com.sms.main.finance.controller;

import com.sms.main.finance.entity.PointOfSale;
import com.sms.main.finance.service.PointOfSaleService;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PointOfSaleController.class)
@AutoConfigureMockMvc(addFilters = false)
class PointOfSaleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PointOfSaleService service;

    @Test
    void testAddPointOfSaleSuccess() throws Exception {
        PointOfSale pos = new PointOfSale();
        pos.setId(1L);
        pos.setCode("POS001");
        pos.setAccountName("Main Cashier");
        pos.setAmount(5000.0);

        when(service.addPointOfSale(any(PointOfSale.class))).thenReturn(pos);

        mockMvc.perform(post("/api/pos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pos)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.code").value("POS001"))
                .andExpect(jsonPath("$.accountName").value("Main Cashier"))
                .andExpect(jsonPath("$.amount").value(5000.0));
    }

    @Test
    void testAddPointOfSaleDuplicateCode() throws Exception {
        PointOfSale pos = new PointOfSale();
        pos.setCode("POS001");

        when(service.addPointOfSale(any(PointOfSale.class)))
                .thenThrow(new IllegalArgumentException("POS with code already exists"));

        mockMvc.perform(post("/api/pos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pos)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("POS with code already exists"));
    }

    @Test
    void testGetAllPos_shouldReturnPage() throws Exception {
        PointOfSale p = new PointOfSale();
        p.setId(2L);
        p.setCode("P2");
        p.setAccountName("A2");

        when(service.findAll(0, 10)).thenReturn(new PageImpl<>(List.of(p), PageRequest.of(0,10), 1));

        mockMvc.perform(get("/api/pos?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].code").value("P2"));
    }

    @Test
    void testUpdatePointOfSale_shouldReturnUpdated() throws Exception {
        PointOfSale updated = new PointOfSale();
        updated.setId(5L);
        updated.setCode("P5");
        updated.setAccountName("Updated");

        when(service.updatePointOfSale(eq(5L), any(Map.class))).thenReturn(updated);

        Map<String, Object> updates = Map.of("accountName", "Updated");

        mockMvc.perform(put("/api/pos/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.accountName").value("Updated"));
    }

    @Test
    void testUpdatePointOfSale_whenInvalid_shouldReturnBadRequest() throws Exception {
        when(service.updatePointOfSale(eq(6L), any(Map.class))).thenThrow(new IllegalArgumentException("Invalid updates"));

        Map<String, Object> updates = Map.of("amount", -10);

        mockMvc.perform(put("/api/pos/6")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid updates"));
    }

    @Test
    void testRemovePointOfSaleSuccess() throws Exception {
        doNothing().when(service).removePointOfSale(eq(1L));

        mockMvc.perform(delete("/api/pos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testRemovePointOfSaleNotFound() throws Exception {
        doThrow(new IllegalArgumentException("POS not found")).when(service).removePointOfSale(eq(99L));

        mockMvc.perform(delete("/api/pos/99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("POS not found"));
    }

}