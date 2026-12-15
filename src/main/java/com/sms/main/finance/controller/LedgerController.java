package com.sms.main.finance.controller;

import com.sms.main.finance.service.LedgerService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/accounting")
public class LedgerController {

    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "ACCOUNTANT", "FINANCE");

    private final LedgerService service;

    public LedgerController(LedgerService service) {
        this.service = service;
    }

    @GetMapping("/trial-balance")
    public ResponseEntity<List<Map<String, Object>>> getTrialBalance(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getTrialBalance(startDate, endDate));
    }

    @GetMapping("/income-statement")
    public ResponseEntity<Map<String, Object>> getIncomeStatement(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getIncomeStatement(startDate, endDate));
    }

    @GetMapping("/balance-sheet")
    public ResponseEntity<Map<String, Object>> getBalanceSheet(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getBalanceSheet(asOfDate));
    }

    @GetMapping("/ledger")
    public ResponseEntity<List<Map<String, Object>>> getAccountLedger(
            @RequestParam String accountCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getAccountLedger(accountCode, startDate, endDate));
    }

    private static boolean isAuthorized(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return role != null && ALLOWED_ROLES.contains(role);
    }
}
