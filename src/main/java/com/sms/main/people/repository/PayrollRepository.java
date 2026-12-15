package com.sms.main.people.repository;

import com.sms.main.people.entity.Payroll;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    Page<Payroll> findAllByOrderByIdDesc(Pageable pageable);

    Page<Payroll> findByEmployeeNameContainingIgnoreCaseOrderByIdDesc(String employeeName, Pageable pageable);

    List<Payroll> findByUserIdInAndPaymentDate(List<Long> userIds, LocalDate paymentDate);

    @Query("SELECT p.paymentDate AS paymentDate, p.salaryType AS salaryType, " +
            "MAX(p.notes) AS notes, COUNT(p) AS employeeCount, " +
            "SUM(p.grossPay) AS totalGrossPay, SUM(p.taxAmount) AS totalTaxAmount, " +
            "SUM(p.netPay) AS totalNetPay, MAX(p.status) AS status " +
            "FROM Payroll p " +
            "GROUP BY p.paymentDate, p.salaryType " +
            "ORDER BY p.paymentDate DESC, p.salaryType ASC")
    List<PayrollSummaryProjection> findPayrollSummaries();

    List<Payroll> findByPaymentDateAndSalaryTypeOrderByIdDesc(LocalDate paymentDate, String salaryType);

    // Payroll runs that were drafted but never released to employees, grouped by
    // payment date and salary type. Lets a draft be found and published later,
    // independently of the session that created it.
    @Query("SELECT p.paymentDate AS paymentDate, p.salaryType AS salaryType, " +
            "COUNT(p) AS draftCount, SUM(p.netPay) AS totalNetPay, MAX(p.id) AS latestPayrollId " +
            "FROM Payroll p " +
            "WHERE p.status = 'Draft' " +
            "GROUP BY p.paymentDate, p.salaryType " +
            "ORDER BY p.paymentDate DESC, p.salaryType ASC")
    List<PayrollDraftBatchProjection> findPendingDraftBatches();

    List<Payroll> findByUserIdOrderByIdDesc(Long userId);


    Page<Payroll> findAllByOrderByEmployeeNameAsc(Pageable pageable);

    List<Payroll> findAllByOrderByEmployeeNameAsc();

    // Returns payrolls for the given calendar year (based on paymentDate). When
    // year is null every payroll is returned, so callers can omit the filter.
    @Query("SELECT p FROM Payroll p WHERE (:year IS NULL OR YEAR(p.paymentDate) = :year) ORDER BY p.employeeName ASC")
    List<Payroll> findByYear(@Param("year") Integer year);

    List<Payroll> findByEmployeeNumberOrderByIdDesc(String employeeNumber);
}
