package com.sms.main.academics.controller;

import com.sms.main.academics.service.StudentPromotionService;
import com.sms.main.students.repository.StudentRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Set;

/**
 * REST endpoint for the Academics &gt; Promote Students page.
 *
 * <ul>
 *   <li>{@code POST /promote} — advance every student's level by one notch.</li>
 * </ul>
 *
 * Restricted to ADMIN, PRINCIPAL, REGISTRAR, ACCOUNTANT and FINANCE.
 */
@RestController
@RequestMapping("/api/student-promotion")
public class StudentPromotionController {

    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "PRINCIPAL", "REGISTRAR", "ACCOUNTANT", "FINANCE");

    private final StudentPromotionService promotionService;

    public StudentPromotionController(StudentPromotionService promotionService) {
        this.promotionService = promotionService;
    }

    private void requireStaff(HttpSession session) {
        String role = normalizeRole((String) session.getAttribute("role"));
        if (!ALLOWED_ROLES.contains(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
    }

    @PostMapping("/promote")
    public ResponseEntity<?> promote(HttpSession session) {
        requireStaff(session);
        StudentPromotionService.PromotionResult result = promotionService.promoteAll();
        return ResponseEntity.ok(Map.of(
                "promoted", result.promoted(),
                "graduated", result.graduated(),
                "skipped", result.skipped(),
                "promotedCount", result.promoted().size(),
                "graduatedCount", result.graduated().size(),
                "skippedCount", result.skipped().size()
        ));
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return "";
        }
        String normalized = role.trim().toUpperCase();
        return normalized.startsWith("ROLE_") ? normalized.substring(5) : normalized;
    }
}