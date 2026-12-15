package com.sms.main.finance.controller;

import com.sms.main.finance.dto.BankStatementLineDTO;
import com.sms.main.finance.dto.BankStatementLineRequestDTO;
import com.sms.main.finance.service.BankStatementLineService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/accounting/bank-statement-lines")
public class BankStatementLineController {

    private static final java.util.Set<String> ALLOWED_ROLES = java.util.Set.of("ADMIN", "ACCOUNTANT", "FINANCE");
    private final BankStatementLineService service;

    public BankStatementLineController(BankStatementLineService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<BankStatementLineDTO>> search(
            @RequestParam Long bankAccountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.search(bankAccountId, startDate, endDate, pageable));
    }

    @GetMapping("/unmatched")
    public ResponseEntity<java.util.List<BankStatementLineDTO>> getUnmatched(HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getUnmatched());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BankStatementLineDTO> getById(@PathVariable Long id, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody BankStatementLineRequestDTO request, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            return ResponseEntity.ok(service.create(request));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PostMapping("/{id}/match")
    public ResponseEntity<?> matchToEntry(@PathVariable Long id,
            @RequestParam Long journalEntryId,
            HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            return ResponseEntity.ok(service.matchToJournalEntry(id, journalEntryId));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            service.delete(id);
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