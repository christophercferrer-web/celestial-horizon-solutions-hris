package com.sms.main.people.controller;

import com.sms.main.people.entity.TrainingRecord;
import com.sms.main.people.service.TrainingRecordService;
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

// Training record entries: CRUD for ADMIN and SECRETARY.
@RestController
@RequestMapping("/api/training-records")
public class TrainingRecordController {

    private final TrainingRecordService service;

    public TrainingRecordController(TrainingRecordService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<TrainingRecord>> getAllTrainingRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getAllTrainingRecords(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainingRecord> getTrainingRecordById(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getTrainingRecordById(id));
    }

    @PostMapping
    public ResponseEntity<TrainingRecord> createTrainingRecord(@RequestBody TrainingRecord record, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.saveTrainingRecord(record));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrainingRecord> updateTrainingRecord(@PathVariable Long id, @RequestBody TrainingRecord updated, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        TrainingRecord existing = service.getTrainingRecordById(id);
        existing.setTrainingName(updated.getTrainingName());
        existing.setTrainingProvider(updated.getTrainingProvider());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        existing.setCertificationExpiry(updated.getCertificationExpiry());
        existing.setHours(updated.getHours());
        existing.setDetails(updated.getDetails());
        return ResponseEntity.ok(service.saveTrainingRecord(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrainingRecord(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        service.deleteTrainingRecord(id);
        return ResponseEntity.ok().build();
    }

    private static boolean canManageHr(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "SECRETARY".equals(role);
    }
}