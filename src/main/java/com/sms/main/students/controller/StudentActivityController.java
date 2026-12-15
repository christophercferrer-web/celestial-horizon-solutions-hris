package com.sms.main.students.controller;

import com.sms.main.students.dto.StudentActivityListDTO;
import com.sms.main.students.entity.StudentActivity;
import com.sms.main.students.service.StudentActivityService;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("api/activities")
public class StudentActivityController {

    private static final Set<String> ACTIVITY_DENIED_ROLES = Set.of("PARENT", "GUARDIAN", "MAINTENANCE");

    private final StudentActivityService service;

    public StudentActivityController(StudentActivityService service) {
        this.service = service;
    }

    @PostMapping("/record")
    public StudentActivity recordActivity(@RequestBody StudentActivity activity, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = (String) session.getAttribute("role");
        if (userKey == null || role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (ACTIVITY_DENIED_ROLES.contains(role.trim().toUpperCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return service.recordActivity(activity);
    }

    @GetMapping("/{id}")
    public StudentActivity getActivity(@PathVariable Long id) {
        return service.getActivity(id);
    }

    @PutMapping("/{id}")
    public StudentActivity updateActivity(@PathVariable Long id, @RequestBody StudentActivity activity, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String role = (String) session.getAttribute("role");
        if (userKey == null || role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (ACTIVITY_DENIED_ROLES.contains(role.trim().toUpperCase(Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return service.updateActivity(id, activity);
    }

    @GetMapping
    public Page<StudentActivityListDTO> getActivityList(
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String section,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String schoolYear,
            @PageableDefault(size = 10) Pageable pageable) {
        return service.getActivityList(studentName, level, section, activityType, schoolYear, pageable);
    }

    @GetMapping("/student/{studentNumber}")
    public Page<StudentActivity> getTimeline(
            @PathVariable String studentNumber,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @PageableDefault(size = 10) Pageable pageable) {
        // Without a window this keeps the original unfiltered query and ordering, so
        // existing callers are unaffected. The school-year dropdown always sends both
        // bounds, which routes to the date-scoped overload.
        if (startDate == null && endDate == null) {
            return service.getTimeline(studentNumber, pageable);
        }
        return service.getTimeline(studentNumber, startDate, endDate, pageable);
    }
    
}