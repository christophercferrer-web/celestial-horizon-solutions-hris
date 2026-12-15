package com.sms.main.academics.controller;

import com.sms.main.academics.service.StudentTransferService;
import com.sms.main.academics.service.StudentTransferService.PreviewResult;
import com.sms.main.academics.service.StudentTransferService.TransferResult;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * REST endpoints for the Academics &gt; Student Transfer page.
 *
 * <ul>
 *   <li>{@code GET /students} — search students to transfer.</li>
 *   <li>{@code GET /sections} — list of available sections.</li>
 *   <li>{@code GET /preview} — preview what will change (no mutation).</li>
 *   <li>{@code POST /execute} — move the student and re-point academic records.</li>
 * </ul>
 *
 * Restricted to ADMIN, REGISTRAR, FINANCE, ACCOUNTANT and CASHIER.
 */
@RestController
@RequestMapping("/api/student-transfer")
public class StudentTransferController {

    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "REGISTRAR", "FINANCE", "ACCOUNTANT", "CASHIER");

    private final StudentTransferService transferService;
    private final StudentRepository studentRepository;

    public StudentTransferController(StudentTransferService transferService,
                                     StudentRepository studentRepository) {
        this.transferService = transferService;
        this.studentRepository = studentRepository;
    }

    private void requireStaff(HttpSession session) {
        String role = normalizeRole((String) session.getAttribute("role"));
        if (!ALLOWED_ROLES.contains(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }
    }

    @GetMapping("/students")
    public List<StudentSummary> searchStudents(@RequestParam(required = false) String name,
                                               HttpSession session) {
        requireStaff(session);
        if (name == null || name.isBlank()) {
            return List.of();
        }
        Pageable pageable = PageRequest.of(0, 50);
        Page<Student> page = studentRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name, pageable);
        return page.getContent().stream()
                .map(s -> new StudentSummary(
                        s.getId(), s.getStudentNumber(), s.getLrn(),
                        s.getFirstName() + " " + s.getLastName(),
                        s.getLevel(), s.getSection(), s.getSchoolYear()))
                .collect(Collectors.toList());
    }

    @GetMapping("/sections")
    public List<String> sections(HttpSession session) {
        requireStaff(session);
        return Arrays.stream(Section.values()).map(Enum::name).toList();
    }

    @GetMapping("/preview")
    public PreviewResult preview(@RequestParam String studentNumber,
                                 @RequestParam String targetSection,
                                 HttpSession session) {
        requireStaff(session);
        return transferService.previewTransfer(studentNumber, targetSection);
    }

    @PostMapping("/execute")
    public TransferResult execute(@RequestBody TransferRequest request, HttpSession session) {
        requireStaff(session);
        return transferService.transferStudent(request.studentNumber(), request.targetSection());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegal(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return "";
        }
        String normalized = role.trim().toUpperCase();
        return normalized.startsWith("ROLE_") ? normalized.substring(5) : normalized;
    }

    public record TransferRequest(String studentNumber, String targetSection) {}

    public record StudentSummary(Long id, String studentNumber, String lrn, String name,
                                 String level, String section, String schoolYear) {}
}
