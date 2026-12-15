package com.sms.main.people.controller;

import com.sms.main.people.entity.EmployeeSeparation;
import com.sms.main.people.service.EmployeeSeparationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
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

// Employee separation / offboarding records: CRUD for ADMIN and SECRETARY.
@RestController
@RequestMapping("/api/employee-separations")
public class EmployeeSeparationController {

    private final EmployeeSeparationService service;

    public EmployeeSeparationController(EmployeeSeparationService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<EmployeeSeparation>> getAllSeparations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getAllSeparations(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeSeparation> getSeparationById(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getSeparationById(id));
    }

    @PostMapping
    public ResponseEntity<EmployeeSeparation> createSeparation(@RequestBody EmployeeSeparation separation, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.saveSeparation(separation));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeSeparation> updateSeparation(@PathVariable Long id, @RequestBody EmployeeSeparation updated, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        EmployeeSeparation existing = service.getSeparationById(id);
        existing.setSeparationType(updated.getSeparationType());
        existing.setEffectiveDate(updated.getEffectiveDate());
        existing.setReason(updated.getReason());
        existing.setExitClearance(updated.getExitClearance());
        existing.setFinalSettlementStatus(updated.getFinalSettlementStatus());
        existing.setProcessedBy(updated.getProcessedBy());
        return ResponseEntity.ok(service.saveSeparation(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeparation(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        service.deleteSeparation(id);
        return ResponseEntity.ok().build();
    }

    private static boolean canManageHr(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "SECRETARY".equals(role);
    }
}