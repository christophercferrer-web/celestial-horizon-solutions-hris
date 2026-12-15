package com.sms.main.academics.controller;

import com.sms.main.academics.dto.TeacherWithUserDTO;
import com.sms.main.academics.entity.Teacher;
import com.sms.main.academics.service.TeacherService;
import com.sms.main.governance.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @PostMapping
    public Teacher createTeacher(@RequestBody Teacher teacher) {
        return teacherService.saveTeacher(teacher);
    }

    @PostMapping("/by-email")
        public ResponseEntity<Object> addTeacherByEmail(
            @RequestParam String email,
            @RequestBody Teacher teacherDetails) {
        return teacherService.addTeacherIfVerified(email, teacherDetails)
            .map(t -> ResponseEntity.<Object>ok(t))
            .orElseGet(() -> ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("User not found or not verified"));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<Long> getTeacherIdByUserId(@PathVariable Long userId) {
        return teacherService.getTeacherByUserId(userId)
                .map(teacher -> ResponseEntity.ok(teacher.getId()))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/details/{userId}")
    public ResponseEntity<Teacher> getTeacherByUserId(@PathVariable Long userId) {
        return teacherService.getTeacherByUserId(userId)
                .map(teacher -> ResponseEntity.ok(teacher))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping
    public ResponseEntity<Page<TeacherWithUserDTO>> getAllTeachers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TeacherWithUserDTO> teachersPage = teacherService.getAllTeachersWithUser(pageable);
        return ResponseEntity.ok(teachersPage);
    }

    @GetMapping("/{id}")
    public Optional<Teacher> getTeacherById(@PathVariable Long id) {
        return teacherService.getTeacherById(id);
    }

    @PutMapping("/{id}")
    public Teacher updateTeacher(@PathVariable Long id, @RequestBody Teacher teacher) {
        teacher.setId(id);
        return teacherService.saveTeacher(teacher);
    }

    @DeleteMapping("/{id}")
    public void deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
    }
    
}