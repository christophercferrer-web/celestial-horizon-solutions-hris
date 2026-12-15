package com.sms.main.people.controller;

import com.sms.main.people.dto.EmployeeAddRequestDTO;
import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.dto.EmployeeSelfUpdateDTO;
import com.sms.main.people.entity.EmployeeDetails;
import com.sms.main.people.service.EmployeeDetailsService;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employee-details")
public class EmployeeDetailsController {

    private final EmployeeDetailsService employeeDetailsService;

    public EmployeeDetailsController(EmployeeDetailsService employeeDetailsService) {
        this.employeeDetailsService = employeeDetailsService;
    }

    @GetMapping
    public ResponseEntity<List<EmployeeDetailsDTO>> getEmployees(
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(employeeDetailsService.getAllEmployees(search));
    }

    // The signed-in user's own merged record — powers about-me.html. Like the
    // page guard in auth.js, only ADMIN and employee accounts may call it.
    @GetMapping("/me")
    public ResponseEntity<EmployeeDetailsDTO> getMyDetails(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        String role = (String) session.getAttribute("role");
        Boolean isEmployee = (Boolean) session.getAttribute("isEmployee");
        if (!"ADMIN".equals(role) && !Boolean.TRUE.equals(isEmployee)) {
            return ResponseEntity.status(403).build();
        }
        return employeeDetailsService.getEmployee(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<EmployeeDetailsDTO> getEmployee(@PathVariable Long userId) {
        return employeeDetailsService.getEmployee(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Users shown in the Add Employee picker: isEmployee = true, ACTIVE, and
    // no HR record yet.
    @GetMapping("/addable")
    public ResponseEntity<List<EmployeeDetailsDTO>> getAddableEmployees() {
        return ResponseEntity.ok(employeeDetailsService.getAddableEmployees());
    }

    // Creates blank HR records for the selected users, seeding what the users
    // table provides; everything else stays blank until edited.
    @PostMapping
    public ResponseEntity<List<EmployeeDetailsDTO>> addEmployees(
            @RequestBody EmployeeAddRequestDTO request) {
        return ResponseEntity.ok(employeeDetailsService.addEmployees(request.getUserIds()));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<EmployeeDetailsDTO> upsertEmployeeDetails(
            @PathVariable Long userId, @RequestBody EmployeeDetails details) {
        return employeeDetailsService.upsertDetails(userId, details)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // About Me "Edit My Details": owner-scoped self-service update. Identity
    // comes from the session, only the whitelisted subset is written, and even
    // ADMIN accounts must use this endpoint for their own record.
    @PutMapping("/me")
    public ResponseEntity<EmployeeDetailsDTO> updateMyDetails(
            HttpSession session, @RequestBody EmployeeSelfUpdateDTO request) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        String role = (String) session.getAttribute("role");
        Boolean isEmployee = (Boolean) session.getAttribute("isEmployee");
        if (!"ADMIN".equals(role) && !Boolean.TRUE.equals(isEmployee)) {
            return ResponseEntity.status(403).build();
        }
        EmployeeDetailsDTO updated = employeeDetailsService.updateOwnDetails(userId, request);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }
}
