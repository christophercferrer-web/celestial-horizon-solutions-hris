package com.sms.main.people.controller;

import com.sms.main.academics.entity.Teacher;
import com.sms.main.governance.entity.User;
import com.sms.main.people.dto.EmployeePayrollEntryDTO;
import com.sms.main.people.dto.EmployeePayrollEntryRequestDTO;
import com.sms.main.people.dto.PayrollCompensationUpdateDTO;
import com.sms.main.people.dto.PayrollDraftBatchDTO;
import com.sms.main.people.dto.PayrollDraftResultDTO;
import com.sms.main.people.dto.PayrollEmployeeDTO;
import com.sms.main.people.dto.PayrollGenerationRequestDTO;
import com.sms.main.people.dto.PayrollLineItemDTO;
import com.sms.main.people.dto.PayrollSummaryDTO;
import com.sms.main.people.entity.EmployeePayrollEntry;
import com.sms.main.people.entity.Payroll;
import com.sms.main.people.entity.PayrollLineItem;
import com.sms.main.people.service.PayrollService;
import com.sms.main.shared.dto.PayslipDTO;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PayrollController.class)
@AutoConfigureMockMvc(addFilters = false)
class PayrollControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PayrollService payrollService;

    @Test
    void testCreatePayroll() throws Exception {
        Payroll payroll = new Payroll();
        payroll.setId(1L);
        payroll.setEmployeeName("Jane Doe");
        payroll.setPosition("Teacher");
        payroll.setSalaryType("Monthly");
        payroll.setAmount(30000.0);
        payroll.setPaymentDate(LocalDate.of(2026, 8, 1));
        payroll.setStatus("Paid");
        payroll.setNotes("August payroll");

        when(payrollService.createPayroll(any(Payroll.class))).thenReturn(payroll);

        mockMvc.perform(post("/api/payroll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payroll)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.employeeName").value("Jane Doe"));
    }

    @Test
    void testGetPayrolls() throws Exception {
        Payroll payroll = new Payroll();
        payroll.setId(2L);
        payroll.setEmployeeName("John Smith");

        when(payrollService.getPayrolls(0, 10, "john"))
                .thenReturn(new PageImpl<>(List.of(payroll), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/payroll?page=0&size=10&search=john"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].employeeName").value("John Smith"));
    }

    @Test
    void getPayrollAlphalist_capsPageSizeAtThirty() throws Exception {
        when(payrollService.getPayrollAlphalist(0, 30, null, null))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 30), 0));

        mockMvc.perform(get("/api/payroll/alphalist").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        verify(payrollService).getPayrollAlphalist(0, 30, null, null);
    }

    @Test
    void getPayrollAlphalist_rejectsInvalidPageAndSize() throws Exception {
        mockMvc.perform(get("/api/payroll/alphalist").param("page", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/payroll/alphalist").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetPayrollEmployees() throws Exception {
        PayrollEmployeeDTO employeeDTO = new PayrollEmployeeDTO(new com.sms.main.governance.entity.User());
        employeeDTO.setUserId(1L);
        employeeDTO.setEmployeeNumber("EMP-001");
        employeeDTO.setEmployeeName("Jane Doe");
        employeeDTO.setStatus("ACTIVE");

        when(payrollService.getAllActiveEmployees()).thenReturn(List.of(employeeDTO));

        mockMvc.perform(get("/api/payroll/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeName").value("Jane Doe"));
    }

    @Test
    void testUpdateEmployeeCompensation() throws Exception {
        PayrollCompensationUpdateDTO request = new PayrollCompensationUpdateDTO();
        request.setBasicSalary(25000.0);
        request.setAllowance(3000.0);

        PayrollEmployeeDTO response = new PayrollEmployeeDTO(new com.sms.main.governance.entity.User());
        response.setUserId(1L);
        response.setEmployeeName("Jane Doe");
        response.setBasicSalary(25000.0);
        response.setAllowance(3000.0);

        when(payrollService.updateEmployeeCompensation(eq(1L), any(PayrollCompensationUpdateDTO.class))).thenReturn(response);

        mockMvc.perform(put("/api/payroll/employees/1/compensation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.basicSalary").value(25000.0))
                .andExpect(jsonPath("$.allowance").value(3000.0));
    }

    @Test
    void testGetEmployeePayrollEntries() throws Exception {
        EmployeePayrollEntryDTO entry = new EmployeePayrollEntryDTO(new com.sms.main.people.entity.EmployeePayrollEntry());
        entry.setId(10L);
        entry.setUserId(1L);
        entry.setEntryName("Rice Subsidy");
        entry.setEntryType("CREDIT");
        entry.setAmount(1500.0);

        when(payrollService.getEmployeePayrollEntries(1L)).thenReturn(List.of(entry));

        mockMvc.perform(get("/api/payroll/employees/1/entries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].entryName").value("Rice Subsidy"));
    }

    @Test
    void testAddEmployeePayrollEntry() throws Exception {
        EmployeePayrollEntryRequestDTO request = new EmployeePayrollEntryRequestDTO();
        request.setEntryName("Late Deduction");
        request.setEntryType("DEBIT");
        request.setAmount(500.0);

        EmployeePayrollEntryDTO response = new EmployeePayrollEntryDTO(new com.sms.main.people.entity.EmployeePayrollEntry());
        response.setId(12L);
        response.setUserId(1L);
        response.setEntryName("Late Deduction");
        response.setEntryType("DEBIT");
        response.setAmount(500.0);

        when(payrollService.addEmployeePayrollEntry(eq(1L), any(EmployeePayrollEntryRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/payroll/employees/1/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entryType").value("DEBIT"));
    }

    @Test
    void testDeleteEmployeePayrollEntry() throws Exception {
        doNothing().when(payrollService).deleteEmployeePayrollEntry(1L, 7L);

        mockMvc.perform(delete("/api/payroll/employees/1/entries/7"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testGeneratePayroll() throws Exception {
        Payroll payroll = new Payroll();
        payroll.setId(50L);
        payroll.setEmployeeName("John Smith");
        payroll.setPaymentDate(LocalDate.of(2026, 9, 15));
        payroll.setGrossPay(22000.0);
        payroll.setTaxAmount(175.05);
        payroll.setNetPay(21824.95);

        PayrollLineItemDTO item = new PayrollLineItemDTO(new com.sms.main.people.entity.PayrollLineItem());
        item.setItemName("Basic Salary");
        item.setEntryType("CREDIT");
        item.setAmount(20000.0);

        PayslipDTO payslip = new PayslipDTO(payroll, List.of(item));

        when(payrollService.generatePayrolls(any(PayrollGenerationRequestDTO.class)))
                .thenReturn(new PayrollDraftResultDTO(List.of(payslip), List.of()));

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 9, 15));

        mockMvc.perform(post("/api/payroll/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payslips[0].payrollId").value(50))
                .andExpect(jsonPath("$.payslips[0].employeeName").value("John Smith"))
                .andExpect(jsonPath("$.skippedEmployees").isEmpty());
    }

    @Test
    void testGeneratePayrollReportsSkippedEmployees() throws Exception {
        Payroll payroll = new Payroll();
        payroll.setId(50L);
        payroll.setEmployeeName("Hannah Ferrer");

        PayslipDTO payslip = new PayslipDTO(payroll, List.of());

        when(payrollService.generatePayrolls(any(PayrollGenerationRequestDTO.class)))
                .thenReturn(new PayrollDraftResultDTO(
                        List.of(payslip),
                        List.of("Christopher Ferrer - basic salary is not set")));

        PayrollGenerationRequestDTO request = new PayrollGenerationRequestDTO();
        request.setSalaryType("Monthly");
        request.setPaymentDate(LocalDate.of(2026, 9, 15));

        mockMvc.perform(post("/api/payroll/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payslips[0].employeeName").value("Hannah Ferrer"))
                .andExpect(jsonPath("$.skippedEmployees[0]")
                        .value("Christopher Ferrer - basic salary is not set"));
    }

    @Test
    void testGetPendingDraftBatches() throws Exception {
        when(payrollService.getPendingDraftBatches())
                .thenReturn(List.of(new PayrollDraftBatchDTO(
                        LocalDate.of(2026, 9, 30), "Monthly", 2L, 50000.0)));

        mockMvc.perform(get("/api/payroll/drafts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].paymentDate").value("2026-09-30"))
                .andExpect(jsonPath("$[0].salaryType").value("Monthly"))
                .andExpect(jsonPath("$[0].draftCount").value(2))
                .andExpect(jsonPath("$[0].totalNetPay").value(50000.0));
    }

    @Test
    void testGetPayrollByIdFound() throws Exception {
        Payroll payroll = new Payroll();
        payroll.setId(3L);
        payroll.setEmployeeName("Ana Cruz");

        when(payrollService.getPayrollById(3L)).thenReturn(payroll);

        mockMvc.perform(get("/api/payroll/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeName").value("Ana Cruz"));
    }

    @Test
    void testGetPayrollByIdNotFound() throws Exception {
        when(payrollService.getPayrollById(99L)).thenThrow(new IllegalArgumentException("Payroll not found"));

        mockMvc.perform(get("/api/payroll/99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Payroll not found"));
    }

    @Test
    void testGetPayslipFound() throws Exception {
        Payroll payroll = new Payroll();
        payroll.setId(88L);
        payroll.setEmployeeName("Ana Cruz");

        PayrollLineItemDTO lineItem = new PayrollLineItemDTO(new com.sms.main.people.entity.PayrollLineItem());
        lineItem.setItemName("Withholding Tax");
        lineItem.setEntryType("DEBIT");
        lineItem.setAmount(1000.0);

        PayslipDTO payslip = new PayslipDTO(payroll, List.of(lineItem));
        when(payrollService.getPayslip(88L)).thenReturn(payslip);

        mockMvc.perform(get("/api/payroll/88/payslip"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeName").value("Ana Cruz"))
                .andExpect(jsonPath("$.lineItems[0].entryType").value("DEBIT"));
    }

    @Test
    void testGetPayslipNotFound() throws Exception {
        when(payrollService.getPayslip(999L)).thenThrow(new IllegalArgumentException("Payroll not found"));

        mockMvc.perform(get("/api/payroll/999/payslip"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Payroll not found"));
    }

    @Test
    void testUpdatePayrollSuccess() throws Exception {
        Payroll payload = new Payroll();
        payload.setEmployeeName("Updated User");
        payload.setPosition("Registrar");
        payload.setSalaryType("Bi-Weekly");
        payload.setAmount(22000.0);
        payload.setPaymentDate(LocalDate.of(2026, 8, 5));
        payload.setStatus("Pending");
        payload.setNotes("Updated notes");

        Payroll updated = new Payroll();
        updated.setId(5L);
        updated.setEmployeeName("Updated User");

        when(payrollService.updatePayroll(eq(5L), any(Payroll.class))).thenReturn(updated);

        mockMvc.perform(put("/api/payroll/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.employeeName").value("Updated User"));
    }

    @Test
    void testUpdatePayrollNotFound() throws Exception {
        Payroll payload = new Payroll();
        payload.setEmployeeName("Missing User");

        when(payrollService.updatePayroll(eq(100L), any(Payroll.class))).thenThrow(new IllegalArgumentException("Payroll not found"));

        mockMvc.perform(put("/api/payroll/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Payroll not found"));
    }

    @Test
    void testDeletePayrollSuccess() throws Exception {
        doNothing().when(payrollService).deletePayroll(7L);

        mockMvc.perform(delete("/api/payroll/7"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeletePayrollNotFound() throws Exception {
        doThrow(new IllegalArgumentException("Payroll not found")).when(payrollService).deletePayroll(111L);

        mockMvc.perform(delete("/api/payroll/111"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Payroll not found"));
    }

    @Test
    void testGetMyPayslipsNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/payroll/mine"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Not logged in"));
    }

    @Test
    void testGetMyPayslipsNotEmployee() throws Exception {
        mockMvc.perform(get("/api/payroll/mine")
                .sessionAttr("userId", 5L)
                .sessionAttr("isEmployee", false))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Only employees can view their payslips"));
    }

    @Test
    void testGetMyPayslipsEmployee() throws Exception {
        PayslipDTO payslip = new PayslipDTO();
        payslip.setPayrollId(88L);
        payslip.setUserId(5L);
        payslip.setEmployeeName("Ana Cruz");
        payslip.setNetPay(25000.0);

        when(payrollService.getPayslipsForUser(5L)).thenReturn(List.of(payslip));

        mockMvc.perform(get("/api/payroll/mine")
                .sessionAttr("userId", 5L)
                .sessionAttr("isEmployee", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeName").value("Ana Cruz"))
                .andExpect(jsonPath("$[0].netPay").value(25000.0));
    }

    @Test
    void testGetEmployeePayslipsNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/payroll/employee/EMP-001/payslips"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Not logged in"));
    }

    @Test
    void testGetEmployeePayslips() throws Exception {
        PayslipDTO payslip = new PayslipDTO();
        payslip.setPayrollId(91L);
        payslip.setEmployeeNumber("EMP-001");
        payslip.setEmployeeName("Ana Cruz");
        payslip.setNetPay(25000.0);

        when(payrollService.getPayslipsForEmployee("EMP-001")).thenReturn(List.of(payslip));

        mockMvc.perform(get("/api/payroll/employee/{employeeNumber}/payslips", "EMP-001")
                        .sessionAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeNumber").value("EMP-001"))
                .andExpect(jsonPath("$[0].employeeName").value("Ana Cruz"))
                .andExpect(jsonPath("$[0].netPay").value(25000.0));
    }

    @Test
    void testGetPayrollSummaries() throws Exception {
        PayrollSummaryDTO summary = new PayrollSummaryDTO();
        summary.setPaymentDate(LocalDate.of(2026, 9, 15));
        summary.setSalaryType("Monthly");
        summary.setPayPeriodLabel("First Half of the Month, Week 37");
        summary.setEmployeeCount(3L);
        summary.setTotalGrossPay(66000.0);
        summary.setTotalTaxAmount(1000.0);
        summary.setTotalNetPay(65000.0);
        summary.setStatus("Generated");

        when(payrollService.getPayrollSummaries(0, 10, null))
                .thenReturn(new PageImpl<>(List.of(summary), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/payroll/summaries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].salaryType").value("Monthly"))
                .andExpect(jsonPath("$.content[0].employeeCount").value(3))
                .andExpect(jsonPath("$.content[0].totalNetPay").value(65000.0));
    }

    @Test
    void testGetPayrollBatch() throws Exception {
        Payroll payroll = new Payroll();
        payroll.setId(42L);
        payroll.setEmployeeName("Ana Cruz");
        payroll.setSalaryType("Monthly");
        payroll.setPaymentDate(LocalDate.of(2026, 9, 15));

        when(payrollService.getPayrollsByBatch(LocalDate.of(2026, 9, 15), "Monthly"))
                .thenReturn(List.of(payroll));

        mockMvc.perform(get("/api/payroll/batch")
                        .param("paymentDate", "2026-09-15")
                        .param("salaryType", "Monthly"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeName").value("Ana Cruz"));
    }

    @Test
    void testGetPayrollBatchNotFound() throws Exception {
        when(payrollService.getPayrollsByBatch(LocalDate.of(2026, 9, 15), "Monthly"))
                .thenThrow(new IllegalArgumentException("Payroll batch not found"));

        mockMvc.perform(get("/api/payroll/batch")
                        .param("paymentDate", "2026-09-15")
                        .param("salaryType", "Monthly"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Payroll batch not found"));
    }

    @Test
    void testDeletePayrollBatch() throws Exception {
        doNothing().when(payrollService).deletePayrollBatch(LocalDate.of(2026, 9, 15), "Monthly");

        mockMvc.perform(delete("/api/payroll/batch")
                        .param("paymentDate", "2026-09-15")
                        .param("salaryType", "Monthly"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeletePayrollBatchNotFound() throws Exception {
        doThrow(new IllegalArgumentException("Payroll batch not found"))
                .when(payrollService).deletePayrollBatch(LocalDate.of(2026, 9, 15), "Monthly");

        mockMvc.perform(delete("/api/payroll/batch")
                        .param("paymentDate", "2026-09-15")
                        .param("salaryType", "Monthly"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Payroll batch not found"));
    }
}
