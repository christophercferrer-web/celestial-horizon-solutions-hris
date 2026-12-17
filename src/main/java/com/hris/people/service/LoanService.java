package com.hris.people.service;

import com.hris.governance.entity.User;
import com.hris.governance.repository.UserRepository;
import com.hris.people.entity.Loan;
import com.hris.people.repository.LoanRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressWarnings("null")
public class LoanService {

    private static final Set<String> SSS_LOAN_CATEGORIES = Set.of("SALARY", "CALAMITY", "EMERGENCY");
    private static final Set<String> PAGIBIG_LOAN_CATEGORIES = Set.of("SALARY", "CALAMITY");

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    public LoanService(LoanRepository loanRepository, UserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
    }

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    public Page<Loan> getAllLoans(Pageable pageable) {
        return loanRepository.findAll(pageable);
    }

    // Type-scoped reads used by the per-program list pages, e.g. the SSS Loan
    // page asks for loanType "SSS". A blank type is treated as "COMPANY" so legacy
    // rows behave exactly as they did before filtering existed.
    public List<Loan> getLoansByEmployeeAndType(Long employeeId, String loanType) {
        return loanRepository.findByEmployeeIdAndLoanType(employeeId, normalizeLoanType(loanType));
    }

    public Page<Loan> getLoansByEmployeeAndType(Long employeeId, String loanType, Pageable pageable) {
        return loanRepository.findByEmployeeIdAndLoanType(employeeId, normalizeLoanType(loanType), pageable);
    }

    public List<Loan> getLoansByEmployeeAndTypeAndCategory(
            Long employeeId, String loanType, String loanCategory) {
        return loanRepository.findByEmployeeIdAndLoanTypeAndLoanCategoryIgnoreCase(
                employeeId, normalizeLoanType(loanType), normalizeLoanCategory(loanType, loanCategory));
    }

    public Page<Loan> getLoansByEmployeeAndTypeAndCategory(
            Long employeeId, String loanType, String loanCategory, Pageable pageable) {
        return loanRepository.findByEmployeeIdAndLoanTypeAndLoanCategoryIgnoreCase(
                employeeId, normalizeLoanType(loanType), normalizeLoanCategory(loanType, loanCategory), pageable);
    }

    public Page<Loan> getAllLoansByType(String loanType, Pageable pageable) {
        return loanRepository.findByLoanType(normalizeLoanType(loanType), pageable);
    }

    public Page<Loan> getAllLoansByTypeAndCategory(
            String loanType, String loanCategory, Pageable pageable) {
        return loanRepository.findByLoanTypeAndLoanCategoryIgnoreCase(
                normalizeLoanType(loanType), normalizeLoanCategory(loanType, loanCategory), pageable);
    }

    public List<Loan> getAllLoansByType(String loanType) {
        return loanRepository.findByLoanType(normalizeLoanType(loanType));
    }

    public List<Loan> getAllLoansByTypeAndCategory(String loanType, String loanCategory) {
        return loanRepository.findByLoanTypeAndLoanCategoryIgnoreCase(
                normalizeLoanType(loanType), normalizeLoanCategory(loanType, loanCategory));
    }

    // Self-service scoping: non-management users (employees) only ever receive
    // the loans registered under their own user id.
    public List<Loan> getLoansByEmployee(Long employeeId) {
        return loanRepository.findByEmployeeId(employeeId);
    }

    public Page<Loan> getLoansByEmployee(Long employeeId, Pageable pageable) {
        return loanRepository.findByEmployeeId(employeeId, pageable);
    }

    public Loan getLoanById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Loan not found"));
    }

    public Loan createLoan(Loan loan) {
        syncEmployeeInfo(loan);
        computeBalance(loan);
        loan.setCreatedAt(LocalDateTime.now());
        loan.setStatus(loan.getStatus() == null || loan.getStatus().isBlank() ? "PENDING" : loan.getStatus());
        loan.setLoanType(normalizeLoanType(loan.getLoanType()));
        loan.setLoanCategory(normalizeLoanCategoryForType(loan.getLoanType(), loan.getLoanCategory()));
        return loanRepository.save(loan);
    }

    @Transactional
    public Loan updateLoan(Long id, Loan updatedLoan) {
        Loan existing = loanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        existing.setEmployeeId(updatedLoan.getEmployeeId());
        existing.setEmployeeName(updatedLoan.getEmployeeName());
        existing.setEmployeeNumber(updatedLoan.getEmployeeNumber());
        existing.setLoanAmount(updatedLoan.getLoanAmount());
        existing.setAmountPaid(updatedLoan.getAmountPaid());
        existing.setInterestRate(updatedLoan.getInterestRate());
        existing.setStartDate(updatedLoan.getStartDate());
        existing.setDueDate(updatedLoan.getDueDate());
        existing.setReason(updatedLoan.getReason());
        existing.setStatus(updatedLoan.getStatus());
        existing.setLoanCategory(normalizeLoanCategoryForType(
                existing.getLoanType(), updatedLoan.getLoanCategory()));
        // loanType is deliberately not copied: the edit form does not manage loan
        // types, so an update must never reset a record's stored type.
        existing.setUpdatedAt(LocalDateTime.now());

        syncEmployeeInfo(existing);
        computeBalance(existing);

        return loanRepository.save(existing);
    }

    public void deleteLoan(Long id) {
        if (!loanRepository.existsById(id)) {
            throw new RuntimeException("Loan not found");
        }
        loanRepository.deleteById(id);
    }

    private void syncEmployeeInfo(Loan loan) {
        if (loan.getEmployeeId() != null) {
            User employee = userRepository.findById(loan.getEmployeeId()).orElse(null);
            if (employee != null) {
                if (loan.getEmployeeName() == null || loan.getEmployeeName().isBlank()) {
                    loan.setEmployeeName(
                        (employee.getFirstName() != null ? employee.getFirstName() : "") + " " +
                        (employee.getLastName() != null ? employee.getLastName() : "")
                    );
                }
                if (loan.getEmployeeNumber() == null || loan.getEmployeeNumber().isBlank()) {
                    loan.setEmployeeNumber(employee.getEmployeeNumber());
                }
            }
        }
    }

    private void computeBalance(Loan loan) {
        Double loanAmount = loan.getLoanAmount() != null ? loan.getLoanAmount() : 0.0;
        Double amountPaid = loan.getAmountPaid() != null ? loan.getAmountPaid() : 0.0;
        loan.setRemainingBalance(Math.max(0.0, loanAmount - amountPaid));
    }

    // Blank loan types mean "COMPANY": every row booked before the program split
    // was an COMPANY loan, and the COMPANY form still omits the field entirely.
    static String normalizeLoanType(String loanType) {
        return (loanType == null || loanType.isBlank()) ? "COMPANY" : loanType;
    }

    private String normalizeLoanCategoryForType(String loanType, String loanCategory) {
        if (!"SSS".equalsIgnoreCase(loanType) && !"PAGIBIG".equalsIgnoreCase(loanType)) {
            return loanCategory;
        }
        return normalizeLoanCategory(loanType, loanCategory);
    }

    private String normalizeLoanCategory(String loanType, String loanCategory) {
        if (loanCategory == null || loanCategory.isBlank()) {
            throw new IllegalArgumentException(loanType + " loan category is required");
        }
        String normalized = loanCategory.trim().toUpperCase(Locale.ROOT);
        Set<String> allowedCategories = "SSS".equalsIgnoreCase(loanType)
                ? SSS_LOAN_CATEGORIES : PAGIBIG_LOAN_CATEGORIES;
        if (!allowedCategories.contains(normalized)) {
            String allowed = "SSS".equalsIgnoreCase(loanType)
                    ? "Salary, Calamity, or Emergency" : "Salary or Calamity";
            throw new IllegalArgumentException(loanType + " loan category must be " + allowed);
        }
        return normalized;
    }

}