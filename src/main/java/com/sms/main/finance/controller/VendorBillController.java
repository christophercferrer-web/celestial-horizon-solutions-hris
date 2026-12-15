package com.sms.main.finance.controller;

import com.sms.main.finance.dto.VendorBillDTO;
import com.sms.main.finance.dto.VendorBillRequestDTO;
import com.sms.main.finance.service.VendorBillService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/accounting/vendor-bills")
public class VendorBillController {

    private static final java.util.Set<String> ALLOWED_ROLES = java.util.Set.of("ADMIN", "ACCOUNTANT", "FINANCE");
    private final VendorBillService service;

    public VendorBillController(VendorBillService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<VendorBillDTO>> search(
            @RequestParam(required = false) String vendorName,
            @RequestParam(required = false) String billNumber,
            Pageable pageable, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.search(vendorName, billNumber, pageable));
    }

    @GetMapping("/open")
    public ResponseEntity<java.util.List<VendorBillDTO>> getOpen(HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getOpenBills());
    }

    @GetMapping("/overdue")
    public ResponseEntity<java.util.List<VendorBillDTO>> getOverdue(
            @RequestParam(required = false) String asOfDate, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        java.time.LocalDate date = asOfDate != null ? java.time.LocalDate.parse(asOfDate) : java.time.LocalDate.now();
        return ResponseEntity.ok(service.getOverdueBills(date));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendorBillDTO> getById(@PathVariable Long id, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody VendorBillRequestDTO request, HttpSession session) {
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
    public ResponseEntity<?> voidBill(@PathVariable Long id, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            service.voidBill(id);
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