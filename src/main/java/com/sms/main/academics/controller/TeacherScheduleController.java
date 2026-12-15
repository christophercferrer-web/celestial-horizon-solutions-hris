package com.sms.main.academics.controller;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.TeacherSchedule;
import com.sms.main.academics.service.TeacherScheduleService;
import com.sms.main.shared.entity.Section;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/schedules")
public class TeacherScheduleController {

    private final TeacherScheduleService scheduleService;

    public TeacherScheduleController(TeacherScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping
    public TeacherSchedule createSchedule(@RequestBody TeacherSchedule schedule) {
        return scheduleService.saveSchedule(schedule);
    }

    @GetMapping
    public ResponseEntity<Page<TeacherSchedule>> getAllSchedules(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String schoolYear) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TeacherSchedule> schedulesPage = scheduleService.getAllSchedulesBySchoolYear(schoolYear, pageable);
        return ResponseEntity.ok(schedulesPage);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeacherSchedule> getScheduleById(@PathVariable Long id) {
        Optional<TeacherSchedule> schedule = scheduleService.getScheduleById(id);
        return schedule.map(ResponseEntity::ok)
                       .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<TeacherSchedule>> getSchedulesByTeacher(
            @PathVariable Long teacherId,
            @RequestParam(required = false) String schoolYear) {
        List<TeacherSchedule> schedules =
                scheduleService.getSchedulesByTeacherIdAndSchoolYear(teacherId, schoolYear);
        if (schedules.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(schedules);
    }

    @GetMapping("/by-level-section")
    public ResponseEntity<List<TeacherSchedule>> getSchedulesByLevelAndSection(
            @RequestParam Level level,
            @RequestParam Section section) {
        List<TeacherSchedule> schedules = scheduleService.getSchedulesByLevelAndSection(level, section);
        if (schedules.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(schedules);
    }

    @PutMapping("/{id}")
    public TeacherSchedule updateSchedule(@PathVariable Long id, @RequestBody TeacherSchedule schedule) {
        return scheduleService.updateSchedule(id, schedule);
    }

    @DeleteMapping("/{id}")
    public void deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
    }
    
}