package com.sms.main.finance.controller;

import com.sms.main.finance.dto.CustomerInvoiceDTO;
import com.sms.main.finance.dto.CustomerInvoiceRequestDTO;
import com.sms.main.finance.service.CustomerInvoiceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/accounting/customer-invoices")
public class CustomerInvoiceController {

    private static final java.util.Set<String> ALLOWED_ROLES = java.util.Set.of("ADMIN", "ACCOUNTANT", "FINANCE");
    private final CustomerInvoiceService service;

    public CustomerInvoiceController(CustomerInvoiceService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<CustomerInvoiceDTO>> search(
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String invoiceNumber,
            Pageable pageable, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.search(customerName, invoiceNumber, pageable));
    }

    @GetMapping("/open")
    public ResponseEntity<java.util.List<CustomerInvoiceDTO>> getOpen(HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getOpenInvoices());
    }

    @GetMapping("/overdue")
    public ResponseEntity<java.util.List<CustomerInvoiceDTO>> getOverdue(
            @RequestParam(required = false) String asOfDate, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        java.time.LocalDate date = asOfDate != null ? java.time.LocalDate.parse(asOfDate) : java.time.LocalDate.now();
        return ResponseEntity.ok(service.getOverdueInvoices(date));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerInvoiceDTO> getById(@PathVariable Long id, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CustomerInvoiceRequestDTO request, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            String createdBy = (String) session.getAttribute("firstName");
            return ResponseEntity.ok(service.create(request, createdBy));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/{id}/payment")
    public ResponseEntity<?> recordPayment(@PathVariable Long id,
            @RequestParam BigDecimal amountPaid,
            HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            String createdBy = (String) session.getAttribute("firstName");
            return ResponseEntity.ok(service.recordPayment(id, amountPaid, createdBy));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PutMapping("/{id}/void")
    public ResponseEntity<?> voidInvoice(@PathVariable Long id, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            service.voidInvoice(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    private static boolean isAuthorized(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return role != null && ALLOWED_ROLES.contains(role);
    }
}