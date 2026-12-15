package com.sms.main.students.controller;

import com.sms.main.academics.entity.Teacher;
import com.sms.main.academics.service.TeacherService;
import com.sms.main.students.dto.StudentQuarterDTO;
import com.sms.main.students.entity.Student;
import com.sms.main.students.service.StudentService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    private static final List<String> ACTIVITY_DENIED_ROLES = List.of("PARENT", "GUARDIAN", "MAINTENANCE");

    private final StudentService studentService;
    private final TeacherService teacherService;

    StudentController(StudentService studentService, TeacherService teacherService) {
        this.studentService = studentService;
        this.teacherService = teacherService;
    }

    @GetMapping("/enrollment")
    public Page<Student> getStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String schoolYear,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        String userKey = (String) session.getAttribute("userKey");
        String role = normalizeRole((String) session.getAttribute("role"));

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        Pageable pageable = PageRequest.of(page, size);

        boolean hasLevel = level != null && !level.isBlank();
        boolean hasName = studentName != null && !studentName.isBlank();

        // A school year narrows the same set of records the branches below would
        // return, so it is applied by resolving each role's scope and running one
        // query. The role checks below are the same ones guarding the unfiltered
        // path, so the year filter can never widen what a caller is allowed to see.
        if (schoolYear != null && !schoolYear.isBlank()) {
            boolean isStaff = "ADMIN".equals(role) || "REGISTRAR".equals(role) ||
                    "ACCOUNTANT".equals(role) || "CASHIER".equals(role) ||
                    "FINANCE".equals(role) || "NURSE".equals(role) ||
                    "LIBRARIAN".equals(role) || "SECRETARY".equals(role) ||
                    "GUIDANCE".equals(role);

            if (isStaff) {
                // Staff see every student; the year and any search just narrow that.
                return studentService.getStudentsBySchoolYear(
                        null, hasLevel ? level : null, null, hasName ? studentName : null,
                        schoolYear, pageable);
            }

            if ("TEACHER".equals(role)) {
                Teacher teacher = teacherService.getTeacherByUserId(userId)
                        .orElseThrow(() -> new RuntimeException("Teacher not found"));

                // Teachers stay confined to their advisory class, matching the
                // unfiltered branch: Preschool and Kindergarten have no sections.
                String section = ("Preschool".equalsIgnoreCase(teacher.getAdvisoryLevel())
                        || "Kindergarten".equalsIgnoreCase(teacher.getAdvisoryLevel()))
                        ? null
                        : teacher.getAdvisorySection();

                return studentService.getStudentsBySchoolYear(
                        null, teacher.getAdvisoryLevel(), section,
                        hasName ? studentName : null, schoolYear, pageable);
            }

            // Guardian/Student: own records only.
            return studentService.getStudentsBySchoolYear(
                    userKey, hasLevel ? level : null, null,
                    hasName ? studentName : null, schoolYear, pageable);
        }

        // Authorized staff see all records, with optional level and name filter.
        // SECRETARY and GUIDANCE are included so they can view the full student
        // master list the way ADMIN, REGISTRAR, and other authorized staff do.
        if ("ADMIN".equals(role) || "REGISTRAR".equals(role) || 
            "ACCOUNTANT".equals(role) || "CASHIER".equals(role) ||
            "FINANCE".equals(role) || "NURSE".equals(role) ||
            "LIBRARIAN".equals(role) || "SECRETARY".equals(role) ||
            "GUIDANCE".equals(role)) {
            if (hasLevel && hasName) {
                return studentService.getStudentsByLevelAndName(level, studentName, pageable);
            }
            if (hasLevel) {
                return studentService.getStudentsByLevel(level, pageable);
            }
            if (hasName) {
                return studentService.getStudentsByName(studentName, pageable);
            }
            return studentService.getAllStudents(pageable);
        } 
        else if ("TEACHER".equals(role)) {
            Optional<Teacher> teacherOpt = teacherService.getTeacherByUserId(userId);
            Teacher teacher = teacherOpt.orElseThrow(() -> new RuntimeException("Teacher not found"));

            if (studentName != null && !studentName.isBlank()) {
                return studentService.getStudentsByLevelSectionAndName(
                        teacher.getAdvisoryLevel(),
                        teacher.getAdvisorySection(),
                        studentName,
                        pageable
                );
            }
            if ("Preschool".equalsIgnoreCase(teacher.getAdvisoryLevel()) || 
                "Kindergarten".equalsIgnoreCase(teacher.getAdvisoryLevel())) {
                return studentService.getStudentsByLevel(
                    teacher.getAdvisoryLevel(),
                    pageable);
                } else {
                return studentService.getStudentsByLevelAndSection(
                    teacher.getAdvisoryLevel(),
                    teacher.getAdvisorySection(),
                    pageable
            );
            }
            
        }

        // Guardian/Student roles: only their own records, optional level and name filter
        if (hasLevel && hasName) {
            return studentService.getStudentsByUserKeyAndLevelAndName(userKey, level, studentName, pageable);
        }
        if (hasLevel) {
            return studentService.getStudentsByUserKeyAndLevel(userKey, level, pageable);
        }
        if (hasName) {
            return studentService.getStudentsByUserKeyAndName(userKey, studentName, pageable);
        }

        return studentService.getStudentsByUserKey(userKey, pageable);
    }
    
    @PutMapping("/{id}/activate")
    public Student activateStudent(@PathVariable Long id, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        return studentService.activateStudent(id);
    }

    @PutMapping("/{id}/deactivate")
    public Student deactivateStudent(@PathVariable Long id, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        return studentService.deactivateStudent(id);
    }

    @PatchMapping("/{id}/quarters")
    public ResponseEntity<Student> patchQuarters(
            @PathVariable Long id,
            @RequestBody StudentQuarterDTO dto) {

        Student updated = studentService.updateQuarters(id, dto);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/lrn")
    public List<String> getStudentLRNs(HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        // Fetch students for this userKey
        List<Student> students = studentService.getStudentsByUserKey(userKey);

        // Extract only the LRN field from each student
        return students.stream()
                    .map(Student::getLrn)   // assuming your Student entity has getLrn()
                    .toList();
    }

    @GetMapping("/student-numbers")
    public List<String> getStudentNumbers(HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = normalizeRole((String) session.getAttribute("role"));

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        List<Student> students = role != null && !ACTIVITY_DENIED_ROLES.contains(role)
                ? studentService.getAllStudents()
                : studentService.getStudentsByUserKey(userKey);

        // Extract only the student number field from each student
        return students.stream()
                    .map(Student::getStudentNumber)
                    .toList();
    }

    @GetMapping("/{studentNumber}/name")
    public String getStudentNameByNumber(@PathVariable String studentNumber, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = normalizeRole((String) session.getAttribute("role"));

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        if (role != null && !ACTIVITY_DENIED_ROLES.contains(role)) {
            return studentService.getStudentNameByNumber(studentNumber);
        } else {
            return studentService.getStudentNameByNumber(studentNumber, userKey);
        }
    }

    @GetMapping("/{studentNumber}/details")
    public StudentLookupResponse getStudentDetailsByNumber(@PathVariable String studentNumber, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = normalizeRole((String) session.getAttribute("role"));

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        Student student = role != null && !ACTIVITY_DENIED_ROLES.contains(role)
                ? studentService.getStudentProfileByStudentNumber(studentNumber)
                : studentService.getStudentProfileByStudentNumber(studentNumber, userKey);

        return new StudentLookupResponse(
                student.getFirstName() + " " + student.getLastName(),
            student.getLevel(),
            student.getSection());
    }

    @GetMapping("/lrn/{lrn}/name")
    public String getStudentNameByLrn(@PathVariable String lrn, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = normalizeRole((String) session.getAttribute("role"));

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        if ("ADMIN".equals(role) || "REGISTRAR".equals(role) || "TEACHER".equals(role) ||
            "ACCOUNTANT".equals(role) || "CASHIER".equals(role) ||
            "FINANCE".equals(role)) {
            return studentService.getStudentNameByLrn(lrn);
        } else {
            return studentService.getStudentNameByLrn(lrn, userKey);
        }
    }

    @GetMapping("/lrn/{lrn}/details")
    public StudentLookupResponse getStudentDetailsByLrn(@PathVariable String lrn, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = normalizeRole((String) session.getAttribute("role"));

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        Student student;
        if ("ADMIN".equals(role) || "REGISTRAR".equals(role) || "TEACHER".equals(role) ||
            "ACCOUNTANT".equals(role) || "CASHIER".equals(role) ||
            "FINANCE".equals(role)) {
            student = studentService.getStudentByLrn(lrn);
        } else {
            student = studentService.getStudentByLrn(lrn, userKey);
        }

        return new StudentLookupResponse(
                student.getFirstName() + " " + student.getLastName(),
                student.getLevel(),
                student.getSection());
    }

    public record StudentLookupResponse(String name, String level, String section) {}


    private String normalizeRole(String role) {
        if (role == null) {
            return "";
        }
        String normalized = role.trim().toUpperCase();
        return normalized.startsWith("ROLE_") ? normalized.substring(5) : normalized;
    }
    @GetMapping("/profile/{studentNumber}")
    public Student getStudentProfileByStudentNumber(@PathVariable String studentNumber, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = normalizeRole((String) session.getAttribute("role"));

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        if ("ADMIN".equals(role) || "REGISTRAR".equals(role) || "TEACHER".equals(role) ||
            "ACCOUNTANT".equals(role) || "CASHIER".equals(role) ||
            "FINANCE".equals(role) || "NURSE".equals(role) || "SECRETARY".equals(role)) {
            return studentService.getStudentProfileByStudentNumber(studentNumber);
        } else {
            return studentService.getStudentProfileByStudentNumber(studentNumber, userKey);
        }
    }

    @PutMapping("/profile/{studentNumber}")
    public Student updateStudentProfile(
            @PathVariable String studentNumber,
            @ModelAttribute Student updatedStudent,
            @RequestParam(value = "image", required = false) MultipartFile image,
            HttpSession session) {

        String userKey = (String) session.getAttribute("userKey");
    String role = normalizeRole((String) session.getAttribute("role"));

        if (userKey == null) {
            throw new RuntimeException("Unauthorized");
        }

        if (image != null && !image.isEmpty()) {
            try {
                String originalName = Paths.get(image.getOriginalFilename() == null ? "image" : image.getOriginalFilename())
                        .getFileName().toString();
                String fileName = System.currentTimeMillis() + "_" + originalName;
                Path filePath = Paths.get("uploads", fileName);
                Files.createDirectories(filePath.getParent());
                Files.write(filePath, image.getBytes());
                updatedStudent.setImagePath(fileName);
            } catch (IOException ex) {
                throw new RuntimeException("Failed to save student image", ex);
            }
        }

        if ("ADMIN".equals(role) || "REGISTRAR".equals(role) || "TEACHER".equals(role) ||
            "ACCOUNTANT".equals(role) || "CASHIER".equals(role) ||
            "FINANCE".equals(role) || "SECRETARY".equals(role)) {
            return studentService.updateStudentProfile(studentNumber, updatedStudent);
        } else {
            return studentService.updateStudentProfile(studentNumber, updatedStudent, userKey);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        Student student = studentService.getStudentById(id);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
    
}