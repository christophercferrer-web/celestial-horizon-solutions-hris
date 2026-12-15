package com.sms.main.people.controller;

import com.sms.main.academics.entity.Grade;
import com.sms.main.people.entity.PayAmount;
import com.sms.main.people.service.PayAmountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PayAmountController.class)
@AutoConfigureMockMvc(addFilters = false)
class PayAmountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PayAmountService service;

    private PayAmount sample;

    @BeforeEach
    void setUp() {
        sample = new PayAmount();
        sample.setId(1L);
        sample.setLevel("Grade 1");
        sample.setPayInterval("Monthly");
        sample.setPayUponEnrollment(1000.0);
        sample.setInstallmentAmount(500.0);
        sample.setTotalAmount(1500.0);
    }

    @Test
    void testCreate() throws Exception {
        when(service.create(any(PayAmount.class))).thenReturn(sample);

        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"Grade 1\",\"payInterval\":\"Monthly\",\"payUponEnrollment\":1000.0,\"installmentAmount\":500.0,\"totalAmount\":1500.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("Grade 1"))
                .andExpect(jsonPath("$.totalAmount").value(1500.0));
    }

    @Test
    void testGetAll() throws Exception {
        when(service.getAll()).thenReturn(List.of(sample));

        mockMvc.perform(get("/api/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].level").value("Grade 1"));
    }

    @Test
    void testGetById() throws Exception {
        when(service.getById(1L)).thenReturn(sample);

        mockMvc.perform(get("/api/payments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testUpdate() throws Exception {
        PayAmount updated = new PayAmount();
        updated.setId(1L);
        updated.setLevel("Grade 2");
        updated.setPayInterval("Quarterly");
        updated.setPayUponEnrollment(2000.0);
        updated.setInstallmentAmount(1000.0);
        updated.setTotalAmount(3000.0);

        when(service.update(Mockito.eq(1L), any(PayAmount.class))).thenReturn(updated);

        mockMvc.perform(put("/api/payments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"Grade 2\",\"payInterval\":\"Quarterly\",\"payUponEnrollment\":2000.0,\"installmentAmount\":1000.0,\"totalAmount\":3000.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("Grade 2"))
                .andExpect(jsonPath("$.totalAmount").value(3000.0));
    }

    @Test
    void testDelete() throws Exception {
        mockMvc.perform(delete("/api/payments/1"))
                .andExpect(status().isOk());

        Mockito.verify(service).delete(1L);
    }

}