package com.sms.main.people.controller;

import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.service.EmployeeDetailsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

// Employee list for the HR dashboard. ADMIN and SECRETARY only.
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeDetailsService employeeDetailsService;

    public EmployeeController(EmployeeDetailsService employeeDetailsService) {
        this.employeeDetailsService = employeeDetailsService;
    }

    @GetMapping
    public ResponseEntity<Page<EmployeeDetailsDTO>> getEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9999") int size,
            HttpSession session) {

        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(employeeDetailsService.getEmployees(
                PageRequest.of(page, size), null));
    }

    private static boolean canManageHr(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "SECRETARY".equals(role);
    }
}
