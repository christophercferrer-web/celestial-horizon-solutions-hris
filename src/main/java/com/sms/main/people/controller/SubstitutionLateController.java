package com.sms.main.people.controller;

import com.sms.main.people.dto.DailyEmployeeMinutesUpdateRequest;
import com.sms.main.people.entity.SubstitutionLate;
import com.sms.main.people.service.SubstitutionLateService;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/substitution")
public class SubstitutionLateController {

    private static final Set<String> HR_ROLES = Set.of(
            "ADMIN", "SECRETARY", "ACCOUNTANT", "FINANCE", "GUIDANCE");

    private final SubstitutionLateService service;

    public SubstitutionLateController(SubstitutionLateService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<SubstitutionLate>> getMonthlyRecords(
            @RequestParam LocalDate date, HttpSession session) {
        requireHrRole(session);
        return ResponseEntity.ok(service.getMonthlyRecords(date.getYear(), date.getMonthValue()));
    }

    @PostMapping
    public ResponseEntity<SubstitutionLate> updateMinutes(
            @RequestBody DailyEmployeeMinutesUpdateRequest request, HttpSession session) {
        requireHrRole(session);
        return ResponseEntity.ok(service.updateMinutes(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id, HttpSession session) {
        requireHrRole(session);
        service.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<List<SubstitutionLate>> getMyRecords(HttpSession session) {
        Object role = session.getAttribute("role");
        String normalized = role == null ? "" : role.toString().trim().toUpperCase();
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User not identified.");
        }
        List<SubstitutionLate> all = service.getAllRecordsForUser(currentUserId);
        if (!HR_ROLES.contains(normalized)) {
            all = all.stream()
                    .filter(r -> currentUserId.equals(r.getUserId()))
                    .toList();
        }
        return ResponseEntity.ok(all);
    }

    private static void requireHrRole(HttpSession session) {
        Object role = session.getAttribute("role");
        String normalized = role == null ? "" : role.toString().trim().toUpperCase();
        if (!HR_ROLES.contains(normalized)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "HR access is required.");
        }
    }
}
