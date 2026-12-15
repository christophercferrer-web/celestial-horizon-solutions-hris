package com.sms.main.people.controller;

import com.sms.main.people.entity.EmployeeAttendance;
import com.sms.main.people.service.EmployeeAttendanceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

// Employee attendance sheets: one row per staff member per year+month.
// ADMIN and SECRETARY only, matching the auth.js page guard.
@RestController
@RequestMapping("/api/employee-attendance")
public class EmployeeAttendanceController {

    private final EmployeeAttendanceService service;

    public EmployeeAttendanceController(EmployeeAttendanceService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public ResponseEntity<Page<EmployeeAttendance>> getMyAttendance(
            @RequestParam int schoolYearStart,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        if (schoolYearStart < 1 || schoolYearStart >= 9999 || page < 0 || size < 1 || size > 10000) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.getAttendanceForEmployee(
                userId, schoolYearStart, PageRequest.of(page, size)));
    }

    @GetMapping("/employee/{userId}")
    public ResponseEntity<Page<EmployeeAttendance>> getEmployeeAttendance(
            @PathVariable Long userId,
            @RequestParam int schoolYearStart,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size,
            HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        if (userId < 1 || schoolYearStart < 1 || schoolYearStart >= 9999
                || page < 0 || size < 1 || size > 10000) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(service.getAttendanceForEmployee(
                userId, schoolYearStart, PageRequest.of(page, size)));
    }

    // READ â€” passing a month also seeds missing sheets first, so the grid
    // always comes back with one row per current employee.
    @GetMapping
    public ResponseEntity<Page<EmployeeAttendance>> getAllAttendance(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9999") int size,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            HttpSession session) {

        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }

        int sheetYear = year != null ? year : java.time.LocalDate.now().getYear();
        int sheetMonth = month != null ? month : 0;
        if (month != null) {
            service.ensureMonthlySheets(sheetYear, sheetMonth);
        }

        return ResponseEntity.ok(service.getAttendance(sheetYear, sheetMonth, PageRequest.of(page, size)));
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeAttendance> getAttendanceById(
            @PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        try {
            return ResponseEntity.ok(service.getAttendanceById(id));
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // UPDATE â€” daily flags only; fields missing from the payload keep their
    // stored value, mirroring StudentAttendanceController.updateAttendance.
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeAttendance> updateAttendance(
            @PathVariable Long id, @RequestBody EmployeeAttendance updated, HttpSession session) {

        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }

        EmployeeAttendance existing;
        try {
            existing = service.getAttendanceById(id);
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }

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

        return ResponseEntity.ok(service.saveAttendance(existing));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttendance(@PathVariable Long id, HttpSession session) {
        if (!canManageHr(session)) {
            return ResponseEntity.status(403).build();
        }
        service.deleteAttendance(id);
        return ResponseEntity.ok().build();
    }

    private static boolean canManageHr(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "SECRETARY".equals(role);
    }
}