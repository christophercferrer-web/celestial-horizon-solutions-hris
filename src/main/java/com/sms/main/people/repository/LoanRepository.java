package com.sms.main.people.repository;

import com.sms.main.people.entity.Loan;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByEmployeeId(Long employeeId);

    Page<Loan> findByEmployeeId(Long employeeId, Pageable pageable);

    Page<Loan> findByStatus(String status, Pageable pageable);

    // Type-scoped reads used by the per-program list pages (e.g. the SSS Loan
    // page only ever asks for loanType "SSS"). Spring maps loanType onto the
    // existing loan_type column, so no query annotation is needed.
    List<Loan> findByEmployeeIdAndLoanType(Long employeeId, String loanType);

    Page<Loan> findByEmployeeIdAndLoanType(Long employeeId, String loanType, Pageable pageable);

    List<Loan> findByEmployeeIdAndLoanTypeAndLoanCategoryIgnoreCase(
            Long employeeId, String loanType, String loanCategory);

    Page<Loan> findByEmployeeIdAndLoanTypeAndLoanCategoryIgnoreCase(
            Long employeeId, String loanType, String loanCategory, Pageable pageable);

    List<Loan> findByLoanType(String loanType);

    Page<Loan> findByLoanType(String loanType, Pageable pageable);

    List<Loan> findByLoanTypeAndLoanCategoryIgnoreCase(String loanType, String loanCategory);

    Page<Loan> findByLoanTypeAndLoanCategoryIgnoreCase(
            String loanType, String loanCategory, Pageable pageable);

}
