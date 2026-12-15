package com.sms.main.people.controller;

import com.sms.main.config.PayrollAccessFilter;
import com.sms.main.people.dto.EmployeePayrollEntryDTO;
import com.sms.main.people.dto.EmployeePayrollEntryRequestDTO;
import com.sms.main.people.dto.PayrollCompensationUpdateDTO;
import com.sms.main.people.dto.PayrollEmployeeDTO;
import com.sms.main.people.dto.PayrollGenerationRequestDTO;
import com.sms.main.people.dto.PayrollSummaryDTO;
import com.sms.main.people.dto.PayrollAlphalistDTO;
import com.sms.main.people.entity.Payroll;
import com.sms.main.people.service.PayrollService;
import com.sms.main.shared.dto.PayslipDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/payroll")
@CrossOrigin
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping
    public ResponseEntity<Payroll> createPayroll(@RequestBody Payroll payroll) {
        return ResponseEntity.ok(payrollService.createPayroll(payroll));
    }

    @GetMapping
    public ResponseEntity<Page<Payroll>> getPayrolls(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(payrollService.getPayrolls(page, size, search));
    }

    @GetMapping("/summaries")
    public ResponseEntity<Page<PayrollSummaryDTO>> getPayrollSummaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer year) {
        Page<PayrollSummaryDTO> summaries = year == null
                ? payrollService.getPayrollSummaries(page, size, search)
                : payrollService.getPayrollSummaries(page, size, search, year);
        return ResponseEntity.ok(summaries);
    }

    @GetMapping("/alphalist")
    public ResponseEntity<Page<PayrollAlphalistDTO>> getPayrollAlphalist(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer year) {
        if (page < 0 || size < 1) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(payrollService.getPayrollAlphalist(page, Math.min(size, 30), search, year));
    }

    @GetMapping("/batch")
    public ResponseEntity<?> getPayrollBatch(
            @RequestParam LocalDate paymentDate,
            @RequestParam String salaryType) {
        try {
            return ResponseEntity.ok(payrollService.getPayrollsByBatch(paymentDate, salaryType));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/batch")
    public ResponseEntity<?> deletePayrollBatch(
            @RequestParam LocalDate paymentDate,
            @RequestParam String salaryType) {
        try {
            payrollService.deletePayrollBatch(paymentDate, salaryType);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/employees")
    public ResponseEntity<List<PayrollEmployeeDTO>> getPayrollEmployees() {
        return ResponseEntity.ok(payrollService.getAllActiveEmployees());
    }

    @PutMapping("/employees/{userId}/compensation")
    public ResponseEntity<?> updateEmployeeCompensation(
            @PathVariable Long userId,
            @RequestBody PayrollCompensationUpdateDTO request
    ) {
        try {
            return ResponseEntity.ok(payrollService.updateEmployeeCompensation(userId, request));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/employees/{userId}/entries")
    public ResponseEntity<?> getEmployeePayrollEntries(@PathVariable Long userId) {
        try {
            List<EmployeePayrollEntryDTO> entries = payrollService.getEmployeePayrollEntries(userId);
            return ResponseEntity.ok(entries);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/employees/{userId}/entries")
    public ResponseEntity<?> addEmployeePayrollEntry(
            @PathVariable Long userId,
            @RequestBody EmployeePayrollEntryRequestDTO request
    ) {
        try {
            return ResponseEntity.ok(payrollService.addEmployeePayrollEntry(userId, request));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/employees/{userId}/entries/{entryId}")
    public ResponseEntity<?> updateEmployeePayrollEntry(
            @PathVariable Long userId,
            @PathVariable Long entryId,
            @RequestBody EmployeePayrollEntryRequestDTO request
    ) {
        try {
            return ResponseEntity.ok(payrollService.updateEmployeePayrollEntry(userId, entryId, request));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/employees/{userId}/entries/{entryId}")
    public ResponseEntity<?> deleteEmployeePayrollEntry(
            @PathVariable Long userId,
            @PathVariable Long entryId
    ) {
        try {
            payrollService.deleteEmployeePayrollEntry(userId, entryId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generatePayroll(@RequestBody PayrollGenerationRequestDTO request) {
        try {
            return ResponseEntity.ok(payrollService.generatePayrolls(request));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // Drafted runs awaiting release, so a draft can be published later without
    // having to re-create it.
    @GetMapping("/drafts")
    public ResponseEntity<?> getPendingDraftBatches() {
        try {
            return ResponseEntity.ok(payrollService.getPendingDraftBatches());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // Releases a drafted payroll batch to employees. force=true skips the drift
    // check and publishes the drafts exactly as computed.
    @PostMapping("/publish")
    public ResponseEntity<?> publishPayrollBatch(
            @RequestParam LocalDate paymentDate,
            @RequestParam String salaryType,
            @RequestParam(defaultValue = "false") boolean force) {
        try {
            return ResponseEntity.ok(payrollService.publishPayrollBatch(paymentDate, salaryType, force));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/mine")
    public ResponseEntity<?> getMyPayslips(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Boolean isEmployee = (Boolean) session.getAttribute("isEmployee");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        if (!Boolean.TRUE.equals(isEmployee)) {
            return ResponseEntity.status(403).body(Map.of("error", "Only employees can view their payslips"));
        }
        try {
            return ResponseEntity.ok(payrollService.getPayslipsForUser(userId));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // Lets payroll administrators (ADMIN/ACCOUNTANT/FINANCE, enforced by
    // PayrollAccessFilter) view any employee's payslips by supplying the employee
    // number, e.g. /api/payroll/employee/EMP-001/payslips. Employees keep using
    // /mine for their own payslips.
    @GetMapping("/employee/{employeeNumber}/payslips")
    public ResponseEntity<?> getEmployeePayslips(
            @PathVariable String employeeNumber,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        if (employeeNumber == null || employeeNumber.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Employee number is required"));
        }
        try {
            return ResponseEntity.ok(payrollService.getPayslipsForEmployee(employeeNumber.trim()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPayrollById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(payrollService.getPayrollById(id));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/{id}/payslip")
    public ResponseEntity<?> getPayslip(@PathVariable Long id) {
        try {
            PayslipDTO payslip = payrollService.getPayslip(id);
            return ResponseEntity.ok(payslip);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePayroll(@PathVariable Long id, @RequestBody Payroll payroll) {
        try {
            return ResponseEntity.ok(payrollService.updatePayroll(id, payroll));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayroll(@PathVariable Long id) {
        try {
            payrollService.deletePayroll(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}
