package com.sms.main.finance.controller;

import com.sms.main.academics.entity.Grade;
import com.sms.main.finance.entity.TuitionFee;
import com.sms.main.finance.service.TuitionFeeService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TuitionFeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class TuitionFeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TuitionFeeService tuitionFeeService;

    @Test
    void testGetAllTuitionFees() throws Exception {
        TuitionFee fee = new TuitionFee();
        fee.setId(1L);
        fee.setLevel("Grade 1");

        when(tuitionFeeService.getAllTuitionFees(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(fee), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/tuition-fees?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].level").value("Grade 1"));
    }

    @Test
    void testGetTuitionFeeById() throws Exception {
        TuitionFee fee = new TuitionFee();
        fee.setId(2L);
        fee.setLevel("Grade 2");

        when(tuitionFeeService.getTuitionFeeById(2L)).thenReturn(fee);

        mockMvc.perform(get("/api/tuition-fees/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("Grade 2"));
    }

    @Test
    void testUpdateTuitionFee() throws Exception {
        TuitionFee fee = new TuitionFee();
        fee.setId(3L);
        fee.setLevel("Grade 3");

        when(tuitionFeeService.updateTuitionFee(eq(3L), Mockito.any(TuitionFee.class))).thenReturn(fee);

        mockMvc.perform(put("/api/tuition-fees/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"Grade 3\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3));
    }
}
