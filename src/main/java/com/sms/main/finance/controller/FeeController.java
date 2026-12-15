package com.sms.main.finance.controller;

import com.sms.main.finance.dto.StudentFeeDTO;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.finance.service.StudentFeeService;
import com.sms.main.students.entity.Student;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/fees")
@CrossOrigin
public class FeeController {

    private final StudentFeeService feeService;

    FeeController(StudentFeeService feeService) {
        this.feeService = feeService;
    }

    @PostMapping
    public ResponseEntity<?> createFee(@RequestBody StudentFee fee, HttpSession session) {
        String userKey = (String) session.getAttribute("userKey");
        String customerName = (String) session.getAttribute("firstName") + " " + (String) session.getAttribute("lastName");
        String contact = (String) session.getAttribute("contact");
        String customerEmail = (String) session.getAttribute("email");
        String gender = (String) session.getAttribute("gender");

         if (userKey == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        // A payment may cover several months at once, sent as one comma-delimited
        // value such as "Oct,Nov". Each token is validated and the list is stored
        // in school-year order so "Nov,Oct" is always recorded as "Oct,Nov".
        if (fee.getPaymentMonth() != null && !fee.getPaymentMonth().isBlank()) {
            String normalized = normalizePaymentMonths(fee.getPaymentMonth());
            if (normalized == null) {
                return ResponseEntity.badRequest().body("Unknown payment month: " + fee.getPaymentMonth());
            }
            fee.setPaymentMonth(normalized);
        } else if ("Monthly".equalsIgnoreCase(fee.getFrequency())) {
            // A monthly statement with no month would show a blank month in the
            // ledger while still claiming to be Monthly billing, so reject it
            // rather than storing a broken row.
            return ResponseEntity.badRequest()
                    .body("A payment month is required for monthly billing.");
        }

        return ResponseEntity.ok(feeService.saveFee(fee, userKey, customerName, contact, customerEmail, gender));
    }

    /**
     * Validates a comma-delimited list of payment months and returns it in
     * school-year order, or {@code null} when any token is not a real month.
     *
     * <p>Blanks and duplicates are removed, so " Oct , Nov ,Oct" becomes "Oct,Nov".
     */
    private String normalizePaymentMonths(String value) {
        // The same August-July order the billing cycle and reminders use.
        List<String> order = List.of("Aug", "Sep", "Oct", "Nov", "Dec", "Jan",
                "Feb", "Mar", "Apr", "May", "Jun", "Jul");

        Set<String> requested = new HashSet<>();
        for (String token : value.split(",")) {
            String month = token.trim();
            if (month.isEmpty()) {
                continue;
            }
            // Accept any casing but always store the canonical name, so "nov" is
            // recorded as "Nov" and still matches the month lookups elsewhere.
            String canonical = order.stream()
                    .filter(candidate -> candidate.equalsIgnoreCase(month))
                    .findFirst()
                    .orElse(null);
            if (canonical == null) {
                return null;
            }
            requested.add(canonical);
        }

        if (requested.isEmpty()) {
            return null;
        }

        return order.stream().filter(requested::contains)
                .collect(Collectors.joining(","));
    }

    /**
     * Converts a school-year display label into the starting year that
     * {@code payment_year} actually stores.
     *
     * <p>The UI offers labels like "2026-2027" but the column holds just the starting
     * year, "2026", so the label is split rather than compared directly. Anything
     * without a separator is passed through unchanged, which keeps a bare "2026" from
     * the Pay Tuition form working too. Returns null for blank input, which the query
     * reads as "do not filter by year".
     */
    private String schoolYearStartYear(String schoolYear) {
        if (schoolYear == null || schoolYear.isBlank()) {
            return null;
        }
        String trimmed = schoolYear.trim();
        int dash = trimmed.indexOf('-');
        String startYear = dash > 0 ? trimmed.substring(0, dash) : trimmed;
        return startYear.isBlank() ? null : startYear;
    }

    @GetMapping("/student-fees")
    public ResponseEntity<Page<StudentFeeDTO>> getStudentFees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String studentNumber,
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String feeType,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String schoolYear,
            HttpSession session) {

        String userKey = (String) session.getAttribute("userKey");
        String role = (String) session.getAttribute("role");

        if (userKey == null || role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Pageable pageable = PageRequest.of(page, size);
        boolean hasFeeType = feeType != null && !feeType.isBlank();
        boolean hasDateRange = startDate != null || endDate != null;
        boolean hasFullAccess = "ADMIN".equals(role) || "REGISTRAR".equals(role) ||
            "ACCOUNTANT".equals(role) || "CASHIER".equals(role) || "FINANCE".equals(role);

        if (hasFeeType || hasDateRange || (schoolYear != null && !schoolYear.isBlank())) {
            return ResponseEntity.ok(feeService.getFeesByFilters(
                hasFullAccess ? null : userKey,
                studentNumber,
                studentName,
                feeType,
                startDate,
                endDate,
                schoolYearStartYear(schoolYear),
                schoolYear == null || schoolYear.isBlank() ? null : schoolYear.trim(),
                pageable));
        }

        // Admin/Registrar can search by number or name, or get all
        if (hasFullAccess) {
            if (studentNumber != null && !studentNumber.isBlank()) {
                return ResponseEntity.ok(feeService.getFeesByStudentNumber(studentNumber, pageable));
            } else if (studentName != null && !studentName.isBlank()) {
                return ResponseEntity.ok(feeService.getFeesByStudentName(studentName, pageable));
            } else {
                return ResponseEntity.ok(feeService.getAllStudentFees(pageable));
            }
        }

        // Guardian/Student roles
        if (studentNumber != null && !studentNumber.isBlank()) {
            return ResponseEntity.ok(feeService.getFeesByStudentNumber(studentNumber, pageable));
        } else if (studentName != null && !studentName.isBlank()) {
            return ResponseEntity.ok(feeService.getFeesByStudentName(studentName, pageable));
        }

        return ResponseEntity.ok(feeService.getFeesByUserKey(userKey, pageable));
    }

    @GetMapping("/reminders")
    public List<StudentFee> getTuitionReminders(
            @RequestParam(required = false) String frequency,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String paymentMonth,
            @RequestParam(required = false) String schoolYear) {

        if ("Cash-Basis".equalsIgnoreCase(frequency)) {
            return List.of();
        }

        List<StudentFee> fees = feeService.getAllTuitionFees().stream()
            .filter(fee -> !"Cash-Basis".equalsIgnoreCase(fee.getFrequency()))
            .toList();

        if (schoolYear != null && !schoolYear.isBlank()) {
            fees = fees.stream()
                    .filter(fee -> schoolYear.equalsIgnoreCase(fee.getSchoolYear()))
                    .toList();
        }

        if (frequency != null && !frequency.isBlank()) {
            fees = fees.stream()
                    .filter(fee -> frequency.equalsIgnoreCase(fee.getFrequency()))
                    .toList();
        }

        if (level != null && !level.isBlank()) {
            fees = fees.stream()
                    .filter(fee -> level.equalsIgnoreCase(fee.getLevel()))
                    .toList();
        }

        if ("Monthly".equalsIgnoreCase(frequency)) {
            fees = feeService.getMonthlyFilteredFees(paymentMonth, fees);
        } else if ("Quarterly".equalsIgnoreCase(frequency)) {
            fees = feeService.getQuarterlyFilteredFees(paymentMonth, fees);
        } else if ("Semi-Annually".equalsIgnoreCase(frequency)) {
            fees = feeService.getSemiAnnualFilteredFees(paymentMonth, fees);
        }

        return fees;
    }

    @GetMapping("/summary-report")
    public ResponseEntity<Page<StudentFeeDTO>> getStudentFeesByDate(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) String feeType,
            HttpSession session) {

        String userKey = (String) session.getAttribute("userKey");
        String role = (String) session.getAttribute("role");

        if (userKey == null || role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Pageable pageable = PageRequest.of(page, size);

        if ("ADMIN".equals(role) || "REGISTRAR".equals(role) || 
            "ACCOUNTANT".equals(role) || "CASHIER".equals(role) ||
            "FINANCE".equals(role)) {
            if (date != null) {
                return ResponseEntity.ok(feeService.getFeesByDate(date, feeType, pageable));
            } else {
                return ResponseEntity.ok(feeService.getAllStudentFees(pageable));
            }
        }

        // For GUARDIAN/STUDENT roles, allow optional filter too
        if (date != null) {
            return ResponseEntity.ok(feeService.getFeesByDate(date, feeType,pageable));
        }

        return ResponseEntity.ok(feeService.getFeesByUserKey(userKey, pageable));
    }
    
    @GetMapping("/soa/{soa}")
    public ResponseEntity<?> getFeeBySOA(@PathVariable String soa) {
        return feeService.getFeeBySOA(soa)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{soaNumber}/invoice")
    public ResponseEntity<StudentFeeDTO> updateInvoiceNumber(
            @PathVariable String soaNumber,
            @RequestBody Map<String, String> payload) {

        String invoiceNumber = payload.get("invoiceNumber");
        String invoiceDateStr = payload.get("invoiceDate");
        String level = payload.get("level");
        String section = payload.get("section");

        if (invoiceNumber == null || invoiceNumber.isBlank()
            || level == null || level.isBlank()
            || section == null || section.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        LocalDate invoiceDate = null;
        if (invoiceDateStr != null && !invoiceDateStr.isBlank()) {
            try {
                invoiceDate = LocalDate.parse(invoiceDateStr);
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest().build(); // invalid date format
            }
        }

        // If you want invoiceDate to be required, enforce it here:
        if (invoiceDate == null) {
            return ResponseEntity.badRequest().build();
        }

        return feeService.updateInvoiceNumberBySoaNumber(soaNumber, invoiceNumber, invoiceDate, level, section)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Edits an existing statement, located by its SOA number.
     *
     * <p>The month list is revalidated through the same normaliser the create
     * endpoint uses, so an edit cannot be used to store a value that a fresh
     * payment would have been rejected for. Months already saved stay in
     * August-July order, which is what the reminders rely on to work out how far
     * the account has actually been paid.
     */
    @PutMapping("/{soaNumber}")
    public ResponseEntity<?> updateFee(
            @PathVariable String soaNumber,
            @RequestBody StudentFee updates,
            HttpSession session) {

        if (session.getAttribute("userKey") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        if (updates.getPaymentMonth() != null && !updates.getPaymentMonth().isBlank()) {
            String normalized = normalizePaymentMonths(updates.getPaymentMonth());
            if (normalized == null) {
                return ResponseEntity.badRequest().body("Unknown payment month: " + updates.getPaymentMonth());
            }
            updates.setPaymentMonth(normalized);
        } else if ("Monthly".equalsIgnoreCase(updates.getFrequency())) {
            return ResponseEntity.badRequest().body("A payment month is required for monthly billing.");
        } else {
            // Not monthly, so the months genuinely do not apply. Clearing them
            // keeps a statement that was switched away from Monthly from
            // lingering as a monthly payment in the reminder lists.
            updates.setPaymentMonth(null);
        }

        return feeService.updateFeeBySoaNumber(soaNumber, updates)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{soaNumber}")
    public ResponseEntity<?> deleteFee(@PathVariable String soaNumber) {
        if (feeService.deleteFeeBySoaNumber(soaNumber)) {
            return ResponseEntity.ok("Fee deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Fee not found");
        }
    }
    
}
