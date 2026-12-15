package com.sms.main.academics.controller;

import com.sms.main.academics.entity.Grade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.academics.service.GradeService;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.dto.StudentAverageDTO;
import com.sms.main.students.dto.StudentSubjectGradeDTO;
import jakarta.servlet.http.HttpSession;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeService gradeService;

    GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    // Create
    @PostMapping
    public Grade createGrade(@RequestBody Grade grade) {
        return gradeService.createGradeWithStudentInfo(grade);
    }

    // Read all
    @GetMapping
    public Page<Grade> getAllGrades(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "140") int size,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Level level,
            @RequestParam(required = false) Section section,
            @RequestParam(required = false) Quarter quarter,
            @RequestParam(required = false) String schoolYear,
            HttpSession session) {

        String role = (String) session.getAttribute("role");

        Pageable pageable = PageRequest.of(page, size);

        if (role == null) {
            throw new RuntimeException("Unauthorized");
        }

        switch (role.toUpperCase()) {
            case "ADMIN":
            case "REGISTRAR":
                // Admin/Registrar can filter by any provided subset of params.
                if (teacherId != null || subjectId != null || level != null || section != null || schoolYear != null) {
                    return gradeService.getGradesByFilters(teacherId, subjectId, level, section, quarter, schoolYear, pageable);
                }
                // Otherwise, return all grades with optional quarter filter.
                return gradeService.getAllGrades(pageable, quarter, schoolYear);

            case "TEACHER":
                // Teachers are never implicitly scoped: without an explicit teacherId
                // they get the same unscoped view as Admin and Registrar, so the
                // summary pages always show every subject for the selected context.
                if (teacherId == null) {
                    return gradeService.getGradesByFilters(null, subjectId, level, section, quarter, schoolYear, pageable);
                }
                // Only an explicit teacherId scopes the query to that teacher's grades.
                return gradeService.getGradesByTeacherAndSubject(teacherId, subjectId, level, section, quarter, schoolYear, pageable);

            default:
                // Other roles: return empty page
                return Page.empty(pageable);
        }
    }

    // Read by ID
    @GetMapping("/{id}")
    public Grade getGradeById(@PathVariable Long id) {
        return gradeService.getGradeById(id)
                .orElseThrow(() -> new RuntimeException("Grade not found"));
    }

    @GetMapping("/average")
    public Page<StudentAverageDTO> getAverageGrades(
            @RequestParam Level level,
            @RequestParam(required = false) Section section,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Quarter quarter,
            @RequestParam(required = false) String schoolYear,
            @PageableDefault(size = 60, sort = "studentName") Pageable pageable) {
        return gradeService.getAverageGrades(level, section, subjectId, quarter, schoolYear, pageable);
    }

    @GetMapping("/per-subject")
    public Page<StudentSubjectGradeDTO> getGradesPerSubject(
            @RequestParam Level level,
            @RequestParam(required = false) Section section,
            Pageable pageable) {
        return gradeService.getGradesPerSubject(level, section, pageable);
    }

    @GetMapping("/per-student")
    public Page<StudentSubjectGradeDTO> getGradesPerStudent(
            @RequestParam String studentNumber,
            @RequestParam(required = false) String schoolYear,
            Pageable pageable) {
        return gradeService.getGradesPerStudentAndSchoolYear(studentNumber, schoolYear, pageable);
    }

    // Update
    @PutMapping("/{id}")
    public Grade updateGrade(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        return gradeService.partialUpdateGrade(id, updates);
    }

    // Recomputes derived grades for every row matching the filters, using the
    // server's own transmutation. Repairs rows damaged by a stale client write.
    @PostMapping("/recompute")
    public Map<String, Object> recomputeGrades(
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Level level,
            @RequestParam(required = false) Section section,
            @RequestParam(required = false) Quarter quarter,
            HttpSession session) {

        if (!canManageGrades(session)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }

        return gradeService.recomputeGrades(teacherId, subjectId, level, section, quarter);
    }

    // Recomputes a single row from its stored components.
    @PostMapping("/{id}/recompute")
    public Grade recomputeGrade(@PathVariable Long id, HttpSession session) {
        if (!canManageGrades(session)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized");
        }

        return gradeService.recomputeGrade(id);
    }

    private boolean canManageGrades(HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (role == null) {
            return false;
        }
        String normalized = role.toUpperCase(Locale.ROOT);
        return normalized.startsWith("ROLE_")
                ? Set.of("ROLE_ADMIN", "ROLE_REGISTRAR", "ROLE_TEACHER", "ROLE_PRINCIPAL")
                        .contains(normalized)
                : Set.of("ADMIN", "REGISTRAR", "TEACHER", "PRINCIPAL").contains(normalized);
    }

    // Delete
    @DeleteMapping("/{id}")
    public String deleteGrade(@PathVariable Long id) {
        gradeService.deleteGrade(id);
        return "Grade with ID " + id + " deleted successfully.";
    }

}