package com.sms.main.people.controller;

import com.sms.main.governance.entity.Roles;
import com.sms.main.people.entity.Loan;
import com.sms.main.people.service.LoanService;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    /**
     * Roles that administer SCA loans. They keep full access: every record is
     * visible and loans may be created, edited and deleted. Any other logged-in
     * user (employees included) only ever receives the loans registered under
     * their own user id - an employee without loans simply gets an empty list.
     */
    private static final Set<String> LOAN_MANAGER_ROLES = Set.of(
            "ADMIN", "ACCOUNTANT", "FINANCE");
    private static final Set<String> SSS_LOAN_CATEGORIES = Set.of("SALARY", "CALAMITY", "EMERGENCY");
    private static final Set<String> PAGIBIG_LOAN_CATEGORIES = Set.of("SALARY", "CALAMITY");

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public Page<Loan> getAllLoans(
            @PageableDefault(sort = "employeeName", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(required = false) String loanType,
            @RequestParam(required = false) String loanCategory,
            HttpSession session) {
        // The per-program list pages scope themselves with ?loanType=, e.g. the
        // SSS Loan page only ever asks for loanType "SSS". Without the param the
        // endpoint behaves exactly as before.
        boolean hasLoanType = loanType != null && !loanType.isBlank();
        boolean hasLoanCategory = loanCategory != null && !loanCategory.isBlank();
        if (hasLoanCategory && !hasLoanType) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "loanType is required with loanCategory");
        }
        validateCategoryFilter(loanType, loanCategory, hasLoanCategory);
        String normalizedCategory = hasLoanCategory ? loanCategory.trim().toUpperCase(Locale.ROOT) : null;
        if (canViewAllLoans(session)) {
            if (hasLoanCategory) {
                return loanService.getAllLoansByTypeAndCategory(loanType, normalizedCategory, pageable);
            }
            return hasLoanType
                    ? loanService.getAllLoansByType(loanType, pageable)
                    : loanService.getAllLoans(pageable);
        }
        if (hasLoanCategory) {
            return loanService.getLoansByEmployeeAndTypeAndCategory(
                    requireUserId(session), loanType, normalizedCategory, pageable);
        }
        return hasLoanType
                ? loanService.getLoansByEmployeeAndType(requireUserId(session), loanType, pageable)
                : loanService.getLoansByEmployee(requireUserId(session), pageable);
    }

    @GetMapping("/all")
    public ResponseEntity<Iterable<Loan>> getAllLoans(
            @RequestParam(required = false) String loanType,
            @RequestParam(required = false) String loanCategory,
            HttpSession session) {
        boolean hasLoanType = loanType != null && !loanType.isBlank();
        boolean hasLoanCategory = loanCategory != null && !loanCategory.isBlank();
        if (hasLoanCategory && !hasLoanType) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "loanType is required with loanCategory");
        }
        validateCategoryFilter(loanType, loanCategory, hasLoanCategory);
        String normalizedCategory = hasLoanCategory ? loanCategory.trim().toUpperCase(Locale.ROOT) : null;
        if (canViewAllLoans(session)) {
            if (hasLoanCategory) {
                return ResponseEntity.ok(loanService.getAllLoansByTypeAndCategory(loanType, normalizedCategory));
            }
            return ResponseEntity.ok(hasLoanType
                    ? loanService.getAllLoansByType(loanType)
                    : loanService.getAllLoans());
        }
        Long userId = requireUserId(session);
        if (hasLoanCategory) {
            return ResponseEntity.ok(
                    loanService.getLoansByEmployeeAndTypeAndCategory(userId, loanType, normalizedCategory));
        }
        return ResponseEntity.ok(hasLoanType
                ? loanService.getLoansByEmployeeAndType(userId, loanType)
                : loanService.getLoansByEmployee(userId));
    }

    @GetMapping("/{id}")
    public Loan getLoanById(@PathVariable Long id, HttpSession session) {
        Loan loan = loanService.getLoanById(id);
        if (!canViewAllLoans(session) && !requireUserId(session).equals(loan.getEmployeeId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only view your own loans");
        }
        return loan;
    }

    @PostMapping
    public Loan createLoan(@RequestBody Loan loan, HttpSession session) {
        requireLoanManager(session);
        try {
            return loanService.createLoan(loan);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PutMapping("/{id}")
    public Loan updateLoan(@PathVariable Long id, @RequestBody Loan updatedLoan, HttpSession session) {
        requireLoanManager(session);
        try {
            return loanService.updateLoan(id, updatedLoan);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLoan(@PathVariable Long id, HttpSession session) {
        requireLoanManager(session);
        try {
            loanService.deleteLoan(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private boolean canViewAllLoans(HttpSession session) {
        return LOAN_MANAGER_ROLES.contains(normalizeRole(session.getAttribute("role")));
    }

    private Long requireUserId(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (!(userId instanceof Long)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not logged in");
        }
        return (Long) userId;
    }

    private void requireLoanManager(HttpSession session) {
        if (!canViewAllLoans(session)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Loan management requires ADMIN, ACCOUNTANT, and FINANCE role");
        }
    }

    private void validateCategoryFilter(String loanType, String loanCategory, boolean hasLoanCategory) {
        if (!hasLoanCategory) {
            return;
        }
        String normalizedLoanType = loanType.trim().toUpperCase(Locale.ROOT);
        Set<String> allowedCategories;
        if ("SSS".equals(normalizedLoanType)) {
            allowedCategories = SSS_LOAN_CATEGORIES;
        } else if ("PAGIBIG".equals(normalizedLoanType)) {
            allowedCategories = PAGIBIG_LOAN_CATEGORIES;
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "loanCategory can only be used with SSS or PAGIBIG loans");
        }
        if (!allowedCategories.contains(loanCategory.trim().toUpperCase(Locale.ROOT))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid loan category for " + normalizedLoanType + " loan");
        }
    }

    private String normalizeRole(Object role) {
        if (role == null) {
            return "";
        }
        String normalized = role.toString().trim().toUpperCase(Locale.ROOT);
        return normalized.startsWith("ROLE_") ? normalized.substring(5) : normalized;
    }
}
