package com.sms.main.people.controller;

import com.sms.main.people.entity.JobPosition;
import com.sms.main.people.service.JobPositionService;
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

// Job position master data: CRUD for ADMIN only.
@RestController
@RequestMapping("/api/job-positions")
public class JobPositionController {

    private final JobPositionService service;

    public JobPositionController(JobPositionService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<JobPosition>> getAllJobPositions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getAllJobPositions(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobPosition> getJobPositionById(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getJobPositionById(id));
    }

    @PostMapping
    public ResponseEntity<JobPosition> createJobPosition(@RequestBody JobPosition position, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.saveJobPosition(position));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobPosition> updateJobPosition(@PathVariable Long id, @RequestBody JobPosition updated, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        JobPosition existing = service.getJobPositionById(id);
        existing.setPositionCode(updated.getPositionCode());
        existing.setPositionTitle(updated.getPositionTitle());
        existing.setIsActive(updated.getIsActive());
        return ResponseEntity.ok(service.saveJobPosition(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJobPosition(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        service.deleteJobPosition(id);
        return ResponseEntity.ok().build();
    }

    private static boolean canManageHr(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "SECRETARY".equals(role);
    }
}