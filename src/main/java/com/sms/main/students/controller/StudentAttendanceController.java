package com.sms.main.students.controller;

import com.sms.main.academics.entity.Level;
import com.sms.main.shared.entity.Section;
import com.sms.main.students.entity.Student;
import com.sms.main.students.entity.StudentAttendance;
import com.sms.main.students.repository.StudentRepository;
import com.sms.main.students.service.StudentAttendanceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/attendance")
public class StudentAttendanceController {

    private final StudentAttendanceService service;
    private final StudentRepository studentRepository;

    public StudentAttendanceController(StudentAttendanceService service, StudentRepository studentRepository) {
        this.service = service;
        this.studentRepository = studentRepository;
    }

    // CREATE
    @PostMapping
    public StudentAttendance createAttendanceWithStudentInfo(@RequestBody StudentAttendance attendance) {
        Student student = studentRepository.findByStudentNumber(attendance.getStudentNumber())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        attendance.setStudentName(student.getLastName() + ", " + student.getFirstName());
        attendance.setGender(student.getGender());

        return service.saveAttendance(attendance);
    }

    // READ ALL
    @GetMapping
    public Page<StudentAttendance> getAllAttendance(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size,
            @RequestParam(required = false) Long teacherId,
            @RequestParam(required = false) Level level,
            @RequestParam(required = false) Section section,
            @RequestParam(required = false) String schoolYear,
            HttpSession session) {

        String role = (String) session.getAttribute("role");
        PageRequest pageable = PageRequest.of(page, size);

        if (role == null) {
            throw new RuntimeException("Unauthorized");
        }

        switch (role.toUpperCase()) {
            case "ADMIN":
            case "REGISTRAR":
                // If full teacher-scope params are provided, use the scoped query.
                if (teacherId != null && level != null && section != null) {
                    return service.getAttendanceByTeacherAndFilters(teacherId, level, section, schoolYear, pageable);
                }
                return service.getAllAttendance(pageable, schoolYear);

            case "TEACHER":
                return service.getAttendanceByTeacherAndFilters(teacherId, level, section, schoolYear, pageable);

            default:
                return Page.empty(pageable);
        }
    }

    @GetMapping("/student")
    public Page<StudentAttendance> getAllAttendance(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "40") int size,
            @RequestParam(required = false) String studentNumber,
            @RequestParam(required = false) String schoolYear,
            HttpSession session) {

        String role = (String) session.getAttribute("role");
        PageRequest pageable = PageRequest.of(page, size);

        if (role == null) {
            throw new RuntimeException("Unauthorized");
        }

        return service.getAttendanceByStudentNumberAndSchoolYear(studentNumber, schoolYear, pageable);
    }

    // READ ONE
    @GetMapping("/{id}")
    public StudentAttendance getAttendanceById(@PathVariable Long id) {
        return service.getAttendanceById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public StudentAttendance updateAttendance(@PathVariable Long id, @RequestBody StudentAttendance updated) {
        StudentAttendance existing = service.getAttendanceById(id);

        // Update daily flags only if provided
        if (updated.getD1() != null) existing.setD1(updated.getD1());
        if (updated.getD2() != null) existing.setD2(updated.getD2());
        if (updated.getD3() != null) existing.setD3(updated.getD3());
        if (updated.getD4() != null) existing.setD4(updated.getD4());
        if (updated.getD5() != null) existing.setD5(updated.getD5());
        if (updated.getD6() != null) existing.setD6(updated.getD6());
        if (updated.getD7() != null) existing.setD7(updated.getD7());
        if (updated.getD8() != null) existing.setD8(updated.getD8());
        if (updated.getD9() != null) existing.setD9(updated.getD9());
        if (updated.getD10() != null) existing.setD10(updated.getD10());
        if (updated.getD11() != null) existing.setD11(updated.getD11());
        if (updated.getD12() != null) existing.setD12(updated.getD12());
        if (updated.getD13() != null) existing.setD13(updated.getD13());
        if (updated.getD14() != null) existing.setD14(updated.getD14());
        if (updated.getD15() != null) existing.setD15(updated.getD15());
        if (updated.getD16() != null) existing.setD16(updated.getD16());
        if (updated.getD17() != null) existing.setD17(updated.getD17());
        if (updated.getD18() != null) existing.setD18(updated.getD18());
        if (updated.getD19() != null) existing.setD19(updated.getD19());
        if (updated.getD20() != null) existing.setD20(updated.getD20());
        if (updated.getD21() != null) existing.setD21(updated.getD21());
        if (updated.getD22() != null) existing.setD22(updated.getD22());
        if (updated.getD23() != null) existing.setD23(updated.getD23());
        if (updated.getD24() != null) existing.setD24(updated.getD24());
        if (updated.getD25() != null) existing.setD25(updated.getD25());
        if (updated.getD26() != null) existing.setD26(updated.getD26());
        if (updated.getD27() != null) existing.setD27(updated.getD27());
        if (updated.getD28() != null) existing.setD28(updated.getD28());
        if (updated.getD29() != null) existing.setD29(updated.getD29());
        if (updated.getD30() != null) existing.setD30(updated.getD30());
        if (updated.getD31() != null) existing.setD31(updated.getD31());

        return service.saveAttendance(existing);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void deleteAttendance(@PathVariable Long id) {
        service.deleteAttendance(id);
    }

}