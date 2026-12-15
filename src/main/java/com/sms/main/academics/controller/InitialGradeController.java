package com.sms.main.academics.controller;

import com.sms.main.academics.entity.InitialGrade;
import com.sms.main.academics.entity.Level;
import com.sms.main.academics.service.InitialGradeService;
import com.sms.main.shared.entity.Section;
import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InitialGradeController {

    private final InitialGradeService initialGradeService;

    public InitialGradeController(InitialGradeService initialGradeService) {
        this.initialGradeService = initialGradeService;
    }

    @GetMapping("/api/initial-grades")
    public Page<InitialGrade> getInitialGrades(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Level level,
            @RequestParam(required = false) Section section,
            HttpSession session) {

        String role = (String) session.getAttribute("role");
        Pageable pageable = PageRequest.of(page, size);

        if (role == null) {
            throw new RuntimeException("Unauthorized");
        }

        switch (role.toUpperCase()) {
            case "ADMIN":
            case "REGISTRAR":
                // If full teacher-scope params are provided, use the scoped query.
                if (teacherId != null && subjectId != null && level != null && section != null) {
                    return initialGradeService.getInitialGrades(teacherId, subjectId, level, section, pageable);
                }
                // Otherwise, return all initial grades.
                return initialGradeService.getAllInitialGrades(pageable);

            case "TEACHER":
                return initialGradeService.getInitialGrades(teacherId, subjectId, level, section, pageable);

            default:
                return Page.empty(pageable);
        }
    }

}