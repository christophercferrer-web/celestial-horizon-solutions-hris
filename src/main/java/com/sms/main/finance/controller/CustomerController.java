package com.sms.main.finance.controller;

import com.sms.main.finance.dto.CustomerDTO;
import com.sms.main.finance.dto.CustomerRequestDTO;
import com.sms.main.finance.service.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/accounting/customers")
public class CustomerController {

    private static final java.util.Set<String> ALLOWED_ROLES = java.util.Set.of("ADMIN", "ACCOUNTANT", "FINANCE");
    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<CustomerDTO>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            Pageable pageable, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.search(name, code, pageable));
    }

    @GetMapping("/active")
    public ResponseEntity<java.util.List<CustomerDTO>> getActive(HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getActiveCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO> getById(@PathVariable Long id, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CustomerRequestDTO request, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            return ResponseEntity.ok(service.create(request));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CustomerRequestDTO request, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            return ResponseEntity.ok(service.update(id, request));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        if (!isAuthorized(session)) return ResponseEntity.status(403).build();
        try {
            service.delete(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    private static boolean isAuthorized(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return role != null && ALLOWED_ROLES.contains(role);
    }
}