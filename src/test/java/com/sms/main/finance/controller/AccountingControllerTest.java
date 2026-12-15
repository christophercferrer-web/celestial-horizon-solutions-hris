package com.sms.main.finance.controller;

import com.sms.main.finance.dto.JournalEntryRequestDTO;
import com.sms.main.finance.entity.AccountType;
import com.sms.main.finance.entity.ChartAccount;
import com.sms.main.finance.entity.JournalEntry;
import com.sms.main.finance.service.ChartAccountService;
import com.sms.main.finance.service.JournalEntryService;
import com.sms.main.finance.service.LedgerService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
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
@WebMvcTest({ChartAccountController.class, JournalEntryController.class, LedgerController.class})
@AutoConfigureMockMvc(addFilters = false)
class AccountingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChartAccountService chartAccountService;

    @MockBean
    private JournalEntryService journalEntryService;

    @MockBean
    private LedgerService ledgerService;

    @Autowired
    private ObjectMapper objectMapper;

    private ChartAccount sampleAccount() {
        ChartAccount a = new ChartAccount();
        a.setId(1L);
        a.setCode("1000");
        a.setName("Cash on Hand");
        a.setAccountType(AccountType.ASSET);
        a.setIsActive(true);
        return a;
    }

    @Test
    void testGetAccountsAllowsFinanceRoles() throws Exception {
        when(chartAccountService.getAllAccounts()).thenReturn(List.of(sampleAccount()));
        for (String role : new String[]{"ADMIN", "ACCOUNTANT", "FINANCE"}) {
            mockMvc.perform(get("/api/accounting/accounts").sessionAttr("role", role))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("1000"));
        }
    }

    @Test
    void testGetAccountsRejectsCashier() throws Exception {
        mockMvc.perform(get("/api/accounting/accounts").sessionAttr("role", "CASHIER"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/accounting/accounts"))
            .andExpect(status().isForbidden());
    }

    @Test
    void testCreateAccountBadRequest() throws Exception {
        when(chartAccountService.createAccount(any(ChartAccount.class)))
            .thenThrow(new RuntimeException("Account code already exists: 1000"));
        mockMvc.perform(post("/api/accounting/accounts")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleAccount())))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testGetEntriesRejectsCashier() throws Exception {
        mockMvc.perform(get("/api/accounting/journal-entries").sessionAttr("role", "CASHIER"))
            .andExpect(status().isForbidden());
    }

    @Test
    void testGetEntriesAllowsAdmin() throws Exception {
        JournalEntry e = new JournalEntry();
        e.setId(1L);
        e.setEntryNumber("JE-2026-0001");
        e.setTotalDebit(new BigDecimal("100.00"));
        e.setTotalCredit(new BigDecimal("100.00"));
        Page<JournalEntry> page = new PageImpl<>(List.of(e), PageRequest.of(0, 20), 1);
        when(journalEntryService.searchEntries(any(), any(), any(), any(), any(), any())).thenReturn(page);
        mockMvc.perform(get("/api/accounting/journal-entries").sessionAttr("role", "ADMIN"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].entryNumber").value("JE-2026-0001"));
    }

    @Test
    void testTrialBalanceAllowsFinance() throws Exception {
        when(ledgerService.getTrialBalance(any(LocalDate.class), any(LocalDate.class))).thenReturn(List.of());
        mockMvc.perform(get("/api/accounting/trial-balance")
                .param("startDate", "2026-01-01").param("endDate", "2026-12-31")
                .sessionAttr("role", "FINANCE"))
            .andExpect(status().isOk());
    }

    @Test
    void testReportsRejectCashier() throws Exception {
        mockMvc.perform(get("/api/accounting/trial-balance")
                .param("startDate", "2026-01-01").param("endDate", "2026-12-31")
                .sessionAttr("role", "CASHIER"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/accounting/income-statement")
                .param("startDate", "2026-01-01").param("endDate", "2026-12-31")
                .sessionAttr("role", "CASHIER"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/accounting/balance-sheet")
                .param("asOfDate", "2026-12-31")
                .sessionAttr("role", "CASHIER"))
            .andExpect(status().isForbidden());
    }

    @Test
    void testCreateJournalEntryDeserializesJsonPayload() throws Exception {
        JournalEntry saved = new JournalEntry();
        saved.setId(5L);
        saved.setEntryNumber("JE-2026-0005");
        saved.setEntryDate(LocalDate.of(2026, 1, 15));
        saved.setStatus("POSTED");
        when(journalEntryService.createEntry(any(JournalEntryRequestDTO.class), any()))
            .thenReturn(saved);

        String payload = "{"
                + "\"entry\":{\"entryDate\":\"2026-01-15\",\"referenceType\":\"MANUAL\","
                + "\"referenceCode\":\"SOA-1\",\"memo\":\"Tuition\"},"
                + "\"lines\":[{\"accountCode\":\"1000\",\"debit\":500.00,\"credit\":null,\"description\":\"Cash\"},"
                + "{\"accountCode\":\"4100\",\"debit\":null,\"credit\":500.00,\"description\":\"Revenue\"}]"
                + "}";

        mockMvc.perform(post("/api/accounting/journal-entries")
                .sessionAttr("role", "ADMIN")
                .sessionAttr("firstName", "Jane")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.entryNumber").value("JE-2026-0005"));

        ArgumentCaptor<JournalEntryRequestDTO> captor = ArgumentCaptor.forClass(JournalEntryRequestDTO.class);
        verify(journalEntryService).createEntry(captor.capture(), eq("Jane"));
        JournalEntryRequestDTO request = captor.getValue();
        assertEquals(LocalDate.of(2026, 1, 15), request.getEntry().getEntryDate());
        assertEquals("MANUAL", request.getEntry().getReferenceType());
        assertEquals("SOA-1", request.getEntry().getReferenceCode());
        assertEquals("Tuition", request.getEntry().getMemo());
        assertEquals(2, request.getLines().size());
        assertEquals("1000", request.getLines().get(0).getAccountCode());
        assertEquals(0, new BigDecimal("500.00").compareTo(request.getLines().get(0).getDebit()));
        assertNull(request.getLines().get(0).getCredit());
        assertEquals("4100", request.getLines().get(1).getAccountCode());
        assertEquals(0, new BigDecimal("500.00").compareTo(request.getLines().get(1).getCredit()));
        assertNull(request.getLines().get(1).getDebit());
    }

    @Test
    void testCreateJournalEntryRejectsUnauthorizedRole() throws Exception {
        mockMvc.perform(post("/api/accounting/journal-entries")
                .sessionAttr("role", "CASHIER")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"entry\":{\"entryDate\":\"2026-01-15\"},\"lines\":[]}"))
            .andExpect(status().isForbidden());
        verifyNoInteractions(journalEntryService);
    }

    @Test
    void testCreateJournalEntryReturnsBadRequestOnServiceError() throws Exception {
        when(journalEntryService.createEntry(any(JournalEntryRequestDTO.class), any()))
            .thenThrow(new RuntimeException("Total debits (500.00) must equal total credits (400.00)"));
        mockMvc.perform(post("/api/accounting/journal-entries")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"entry\":{\"entryDate\":\"2026-01-15\"},\"lines\":[]}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().string("Total debits (500.00) must equal total credits (400.00)"));
    }
}
