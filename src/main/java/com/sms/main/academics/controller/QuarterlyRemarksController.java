package com.sms.main.academics.controller;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.QuarterlyRemarks;
import com.sms.main.academics.service.QuarterlyRemarksService;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import com.sms.main.students.repository.StudentRepository;
import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/remarks")
public class QuarterlyRemarksController {

    private final QuarterlyRemarksService service;
    private final StudentRepository studentRepository;

    QuarterlyRemarksController(QuarterlyRemarksService service, StudentRepository studentRepository) {
        this.service = service;
        this.studentRepository = studentRepository;
    }

    // ✅ GET by ID
    @GetMapping("/{id}")
    public QuarterlyRemarks getRemarksById(@PathVariable Long id) {
        return service.getRemarksById(id)
                .orElseThrow(() -> new RuntimeException("Remarks not found with id " + id));
    }

    // ✅ Paginated GET
    @GetMapping
    public Page<QuarterlyRemarks> getAllRemarks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) Long teacherId,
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
                if (teacherId != null && level != null && section != null) {
                    return service.getRemarksByTeacherAndSection(teacherId, level, section, pageable);
                }
                // Otherwise, return all remarks.
                return service.getAllRemarks(pageable);

            case "TEACHER":
                // Teachers see only their own remarks, filtered by advisory or params
                return service.getRemarksByTeacherAndSection(teacherId, level, section, pageable);

            default:
                // Other roles: return empty page
                return Page.empty(pageable);
        }
    }

    // ✅ Paginated GET by student number
    @GetMapping("/student/{studentNumber}")
    public Page<QuarterlyRemarks> getRemarksByStudentNumber(
            @PathVariable String studentNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            @RequestParam(required = false) String schoolYear) {
        return service.getRemarksByStudentNumberAndSchoolYear(
                studentNumber, schoolYear, PageRequest.of(page, size));
    }

    // ✅ CREATE
    @PostMapping
    public QuarterlyRemarks createRemarksWithStudentInfo(@RequestBody QuarterlyRemarks quarterlyRemarks) {
        // Find student by studentNumber
        Student student = studentRepository.findByStudentNumber(quarterlyRemarks.getStudentNumber())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Populate student info
        quarterlyRemarks.setStudentName(student.getLastName() + ", " + student.getFirstName());
        quarterlyRemarks.setGender(student.getGender());

        return service.saveRemarks(quarterlyRemarks);
    }

    // ✅ UPDATE
    @PutMapping("/{id}")
    public QuarterlyRemarks updateRemarks(@PathVariable Long id, @RequestBody QuarterlyRemarks remarks) {
        return service.updateRemarks(id, remarks);
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public void deleteRemarks(@PathVariable Long id) {
        service.deleteRemarks(id);
    }
    
}