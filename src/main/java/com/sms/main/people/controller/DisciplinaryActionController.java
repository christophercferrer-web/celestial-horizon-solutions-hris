package com.sms.main.people.controller;

import com.sms.main.people.entity.DisciplinaryAction;
import com.sms.main.people.service.DisciplinaryActionService;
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

// Disciplinary action records: CRUD for ADMIN and SECRETARY.
@RestController
@RequestMapping("/api/disciplinary-actions")
public class DisciplinaryActionController {

    private final DisciplinaryActionService service;

    public DisciplinaryActionController(DisciplinaryActionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<DisciplinaryAction>> getAllDisciplinaryActions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getAllDisciplinaryActions(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DisciplinaryAction> getDisciplinaryActionById(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getDisciplinaryActionById(id));
    }

    @PostMapping
    public ResponseEntity<DisciplinaryAction> createDisciplinaryAction(@RequestBody DisciplinaryAction action, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.saveDisciplinaryAction(action));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DisciplinaryAction> updateDisciplinaryAction(@PathVariable Long id, @RequestBody DisciplinaryAction updated, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        DisciplinaryAction existing = service.getDisciplinaryActionById(id);
        existing.setActionType(updated.getActionType());
        existing.setActionDate(updated.getActionDate());
        existing.setReason(updated.getReason());
        existing.setDetails(updated.getDetails());
        existing.setRecordedBy(updated.getRecordedBy());
        return ResponseEntity.ok(service.saveDisciplinaryAction(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDisciplinaryAction(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        service.deleteDisciplinaryAction(id);
        return ResponseEntity.ok().build();
    }

    private static boolean canManageHr(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "SECRETARY".equals(role);
    }
}