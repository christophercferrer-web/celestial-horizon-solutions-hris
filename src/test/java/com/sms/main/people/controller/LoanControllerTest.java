package com.sms.main.people.controller;

import com.sms.main.people.entity.Loan;
import com.sms.main.people.service.LoanService;
import org.junit.jupiter.api.Test;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
@AutoConfigureMockMvc(addFilters = false)
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LoanService loanService;

    private Loan loan(Long id, Long employeeId, String employeeName) {
        Loan loan = new Loan();
        loan.setId(id);
        loan.setEmployeeId(employeeId);
        loan.setEmployeeName(employeeName);
        loan.setLoanAmount(1000.0);
        return loan;
    }

    @Test
    void financeRolesKeepFullAccessToEveryLoan() throws Exception {
        for (String role : List.of("ADMIN", "ACCOUNTANT", "FINANCE")) {
            Loan all = loan(1L, 3L, "Other Employee");
            when(loanService.getAllLoans(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(all), PageRequest.of(0, 50), 1));

            // No userId in the session: manager roles must not be scoped at all.
            mockMvc.perform(get("/api/loans").sessionAttr("role", role))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].employeeName").value("Other Employee"));

            verify(loanService, never()).getLoansByEmployee(anyLong(), any(Pageable.class));
        }
    }

    @Test
    void employeeOnlyReceivesOwnLoans() throws Exception {
        Loan mine = loan(4L, 7L, "Doe, Jane");

        when(loanService.getLoansByEmployee(eq(7L), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(mine), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/loans")
                .sessionAttr("role", "TEACHER")
                .sessionAttr("userId", 7L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].employeeName").value("Doe, Jane"));

        verify(loanService, never()).getAllLoans(any(Pageable.class));
    }

    @Test
    void financeRolesCanFilterSssLoansByCategory() throws Exception {
        Loan salary = loan(1L, 3L, "Other Employee");
        salary.setLoanCategory("SALARY");
        when(loanService.getAllLoansByTypeAndCategory(eq("SSS"), eq("SALARY"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(salary), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/loans")
                .param("loanType", "SSS")
                .param("loanCategory", "salary")
                .sessionAttr("role", "FINANCE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].loanCategory").value("SALARY"));

        verify(loanService).getAllLoansByTypeAndCategory(eq("SSS"), eq("SALARY"), any(Pageable.class));
    }

    @Test
    void employeeCategoryFilterRemainsScopedToOwnLoans() throws Exception {
        Loan mine = loan(4L, 7L, "Doe, Jane");
        mine.setLoanCategory("CALAMITY");
        when(loanService.getLoansByEmployeeAndTypeAndCategory(
                eq(7L), eq("SSS"), eq("CALAMITY"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(mine), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/loans")
                .param("loanType", "SSS")
                .param("loanCategory", "CALAMITY")
                .sessionAttr("role", "TEACHER")
                .sessionAttr("userId", 7L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].employeeId").value(7))
            .andExpect(jsonPath("$.content[0].loanCategory").value("CALAMITY"));

        verify(loanService, never()).getAllLoansByTypeAndCategory(
                any(String.class), any(String.class), any(Pageable.class));
    }

    @Test
    void categoryFilterRequiresSssAndKnownCategory() throws Exception {
        mockMvc.perform(get("/api/loans")
                .param("loanType", "SCA")
                .param("loanCategory", "SALARY")
                .sessionAttr("role", "ADMIN"))
            .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/loans")
                .param("loanType", "SSS")
                .param("loanCategory", "OTHER")
                .sessionAttr("role", "ADMIN"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void financeRolesCanFilterPagibigLoansByCategory() throws Exception {
        Loan calamity = loan(1L, 3L, "Other Employee");
        calamity.setLoanCategory("CALAMITY");
        when(loanService.getAllLoansByTypeAndCategory(eq("PAGIBIG"), eq("CALAMITY"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(calamity), PageRequest.of(0, 50), 1));

        mockMvc.perform(get("/api/loans")
                .param("loanType", "PAGIBIG")
                .param("loanCategory", "calamity")
                .sessionAttr("role", "FINANCE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].loanCategory").value("CALAMITY"));

        verify(loanService).getAllLoansByTypeAndCategory(eq("PAGIBIG"), eq("CALAMITY"), any(Pageable.class));
    }

    @Test
    void pagibigCategoryFilterRejectsEmergency() throws Exception {
        mockMvc.perform(get("/api/loans")
                .param("loanType", "PAGIBIG")
                .param("loanCategory", "EMERGENCY")
                .sessionAttr("role", "ADMIN"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void employeeWithoutLoansGetsAnEmptyList() throws Exception {
        when(loanService.getLoansByEmployee(eq(9L), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 50), 0));

        mockMvc.perform(get("/api/loans")
                .sessionAttr("role", "STAFF")
                .sessionAttr("userId", 9L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0))
            .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void unauthenticatedRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/loans"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void employeeCannotReadAnotherEmployeesLoan() throws Exception {
        when(loanService.getLoanById(5L)).thenReturn(loan(5L, 3L, "Other Employee"));

        mockMvc.perform(get("/api/loans/5")
                .sessionAttr("role", "TEACHER")
                .sessionAttr("userId", 7L))
            .andExpect(status().isForbidden());
    }

    @Test
    void employeeCanReadOwnLoan() throws Exception {
        when(loanService.getLoanById(5L)).thenReturn(loan(5L, 7L, "Doe, Jane"));

        mockMvc.perform(get("/api/loans/5")
                .sessionAttr("role", "TEACHER")
                .sessionAttr("userId", 7L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employeeName").value("Doe, Jane"));
    }

    @Test
    void rolesOutsideTheFinanceTrioAreScopedToTheirOwnLoans() throws Exception {
        // ADMIN, ACCOUNTANT and FINANCE are the only roles that may see every
        // loan. Anyone else - including roles that used to see the full table -
        // must only ever receive their own records.
        for (String role : List.of("SECRETARY", "REGISTRAR", "PRINCIPAL", "TEACHER")) {
            when(loanService.getLoansByEmployee(eq(7L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(loan(4L, 7L, "Doe, Jane")), PageRequest.of(0, 50), 1));

            mockMvc.perform(get("/api/loans")
                    .sessionAttr("role", role)
                    .sessionAttr("userId", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].employeeName").value("Doe, Jane"));

            verify(loanService, never()).getAllLoans(any(Pageable.class));
        }
    }

    @Test
    void employeeCannotCreateLoans() throws Exception {
        mockMvc.perform(post("/api/loans")
                .sessionAttr("role", "TEACHER")
                .sessionAttr("userId", 7L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"loanAmount\":500}"))
            .andExpect(status().isForbidden());

        verify(loanService, never()).createLoan(any(Loan.class));
    }

    @Test
    void adminCanCreateLoans() throws Exception {
        when(loanService.createLoan(any(Loan.class))).thenReturn(loan(1L, 7L, "Doe, Jane"));

        mockMvc.perform(post("/api/loans")
                .sessionAttr("role", "ADMIN")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"loanAmount\":500}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.employeeName").value("Doe, Jane"));
    }
}
