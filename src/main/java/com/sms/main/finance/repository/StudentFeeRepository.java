package com.sms.main.finance.repository;

import com.sms.main.finance.entity.Payment;
import com.sms.main.finance.entity.StudentFee;
import com.sms.main.finance.service.StudentFeeService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    
    boolean existsByInvoiceNumber(String invoiceNumber);
    
    Optional<StudentFee> findByInvoiceNumber(String invoiceNumber);

    List<StudentFee> findByFeeType(String feeType);

    // Check if a Fee exists by SOA number
    boolean existsBySoaNumber(String soaNumber);

    // Delete Fee(s) by SOA number
    @Modifying
    @Transactional
    void deleteBySoaNumber(String soaNumber);

    Optional<StudentFee> findByLrn(String lrn);

    Optional<StudentFee> findBySoaNumber(String soaNumber);

    // ✅ Add a paginated version
    @Query("SELECT f FROM StudentFee f WHERE f.userKey = :userKey")
    Page<StudentFee> findByUserKey(@Param("userKey") String userKey, Pageable pageable);

    Page<StudentFee> findByStudentNumberContainingIgnoreCaseOrderByIdDesc(String studentNumber, Pageable pageable);

    Page<StudentFee> findByStudentNameContainingIgnoreCaseOrderByIdDesc(String studentName, Pageable pageable);

    // The statement list is scoped by school year, and that window has to be
    // matched against the transaction date rather than "date". "date" is the
    // cashier-typed Date of Payment, and StudentFeeService.updateInvoiceNumberBySoaNumber
    // later overwrites it with the invoice date, so it is both user-editable and
    // self-contradictory. Filtering on it hid valid statements whenever a payment
    // was recorded with a back-dated payment day (e.g. a June payment processed in
    // October, which belongs to SY 2026-2027). transDate is stamped server-side on
    // save and is not user-editable, so it is the trustworthy key for the cycle.
    // COALESCE keeps legacy rows whose trans_date was never populated from
    // dropping out of the list entirely.
    // School-year scoping has two parts, because the two year columns on this table are
    // populated differently.
    //
    // school_year is stamped on every row by StudentFeeService and is the primary
    // filter. payment_year is only recorded for monthly tuition, so it survives solely
    // as a legacy fallback on the date bounds: a row written before either year column
    // existed can still be matched by the year its payment settles.
    //
    // The date bounds themselves read COALESCE(transDate, date) rather than date alone.
    // "date" is the cashier-typed invoice/payment day, and updateInvoiceNumberBySoaNumber
    // later overwrites it with the invoice date, so it is both user-editable and
    // self-contradictory. transDate is stamped server-side on save.
        @Query("SELECT f FROM StudentFee f " +
           "WHERE (:userKey IS NULL OR f.userKey = :userKey) " +
           "AND (:studentNumber IS NULL OR LOWER(f.studentNumber) LIKE LOWER(CONCAT('%', :studentNumber, '%'))) " +
           "AND (:studentName IS NULL OR LOWER(f.studentName) LIKE LOWER(CONCAT('%', :studentName, '%'))) " +
           "AND (:feeType IS NULL OR LOWER(f.feeType) = LOWER(:feeType)) " +
           "AND (:schoolYear IS NULL OR f.schoolYear = :schoolYear) " +
           "AND (:startDate IS NULL OR COALESCE(f.transDate, f.date) >= :startDate OR f.paymentYear = :schoolYearStartYear) " +
           "AND (:endDate IS NULL OR COALESCE(f.transDate, f.date) <= :endDate OR f.paymentYear = :schoolYearStartYear) ORDER BY f.id DESC")
        Page<StudentFee> findByFilters(
            @Param("userKey") String userKey,
            @Param("studentNumber") String studentNumber,
            @Param("studentName") String studentName,
            @Param("feeType") String feeType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("schoolYearStartYear") String schoolYearStartYear,
            @Param("schoolYear") String schoolYear,
            Pageable pageable);

    Page<StudentFee> findByDate(LocalDate date, Pageable pageable);

    Page<StudentFee> findByDateAndFeeType(LocalDate date, String feeType, Pageable pageable);

    Page<StudentFee> findAllByOrderByIdDesc(Pageable pageable);
    
}