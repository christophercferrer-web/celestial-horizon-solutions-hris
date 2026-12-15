package com.sms.main.people.controller;

import com.sms.main.people.entity.PerformanceEvaluation;
import com.sms.main.people.service.PerformanceEvaluationService;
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

// Performance evaluation records: CRUD for ADMIN and SECRETARY.
@RestController
@RequestMapping("/api/performance-evaluations")
public class PerformanceEvaluationController {

    private final PerformanceEvaluationService service;

    public PerformanceEvaluationController(PerformanceEvaluationService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<PerformanceEvaluation>> getAllEvaluations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getAllEvaluations(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PerformanceEvaluation> getEvaluationById(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getEvaluationById(id));
    }

    @PostMapping
    public ResponseEntity<PerformanceEvaluation> createEvaluation(@RequestBody PerformanceEvaluation evaluation, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.saveEvaluation(evaluation));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PerformanceEvaluation> updateEvaluation(@PathVariable Long id, @RequestBody PerformanceEvaluation updated, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        PerformanceEvaluation existing = service.getEvaluationById(id);
        existing.setReviewPeriod(updated.getReviewPeriod());
        existing.setReviewDate(updated.getReviewDate());
        existing.setReviewer(updated.getReviewer());
        existing.setRating(updated.getRating());
        existing.setGoals(updated.getGoals());
        existing.setComments(updated.getComments());
        return ResponseEntity.ok(service.saveEvaluation(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvaluation(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        service.deleteEvaluation(id);
        return ResponseEntity.ok().build();
    }

    private static boolean canManageHr(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "SECRETARY".equals(role);
    }
}