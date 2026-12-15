package com.sms.main.people.controller;

import com.sms.main.people.entity.Leave;
import com.sms.main.people.service.LeaveService;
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

// Employee leave applications: full CRUD for ADMIN and SECRETARY, plus a
// "my leaves" read endpoint so staff can view their own applications.
// The auth.js page guard and this controller allow the same roles.
@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService service;

    public LeaveController(LeaveService service) {
        this.service = service;
    }

    // READ â€” all leave applications (ADMIN only)
    @GetMapping
    public ResponseEntity<Page<Leave>> getAllLeaves(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {

        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getAllLeaves(PageRequest.of(page, size)));
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<Leave> getLeaveById(
            @PathVariable Long id, HttpSession session) {

        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        try {
            return ResponseEntity.ok(service.getLeaveById(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // READ â€” current user's own leave applications
    @GetMapping("/my-leaves")
    public ResponseEntity<Page<Leave>> getMyLeaves(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(service.getLeavesByUserId(userId, PageRequest.of(page, size)));
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Leave> createLeave(
            @RequestBody Leave leave, HttpSession session) {

        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.createLeave(leave));
    }

    // UPDATE â€” status/approval fields are the main targets, but all fields can
    // be edited through this endpoint.
    @PutMapping("/{id}")
    public ResponseEntity<Leave> updateLeave(
            @PathVariable Long id, @RequestBody Leave updated, HttpSession session) {

        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        try {
            return ResponseEntity.ok(service.updateLeave(id, updated));
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLeave(@PathVariable Long id, HttpSession session) {

        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        service.deleteLeave(id);
        return ResponseEntity.ok().build();
    }

    private static boolean canManageHr(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "SECRETARY".equals(role);
    }
}