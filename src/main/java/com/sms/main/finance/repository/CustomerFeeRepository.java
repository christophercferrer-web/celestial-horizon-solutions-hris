package com.sms.main.finance.repository;

import com.sms.main.finance.entity.CustomerFee;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerFeeRepository extends JpaRepository<CustomerFee, Long> {

    boolean existsBySoaNumber(String soaNumber);

    Optional<CustomerFee> findBySoaNumber(String soaNumber);

    Optional<CustomerFee> findByInvoiceNumber(String invoiceNumber);

    Page<CustomerFee> findAllByOrderByIdDesc(Pageable pageable);

    Page<CustomerFee> findByCustomerNameContainingIgnoreCaseOrderByIdDesc(String customerName, Pageable pageable);

    Page<CustomerFee> findBySoaNumberContainingIgnoreCaseOrderByIdDesc(String soaNumber, Pageable pageable);

    // ✅ Unified search: matches customer name or SOA number (partial, case-insensitive)
    @Query("SELECT f FROM CustomerFee f "
         + "WHERE (:search IS NULL OR :search = '' "
         + "       OR LOWER(f.customerName) LIKE LOWER(CONCAT('%', :search, '%')) "
         + "       OR LOWER(f.soaNumber) LIKE LOWER(CONCAT('%', :search, '%'))) "
         + "ORDER BY f.id DESC")
    Page<CustomerFee> search(@Param("search") String search, Pageable pageable);

    // Statement list filtering. Two corrections live here:
    //
    // 1. The date bounds read COALESCE(transDate, date) rather than date alone.
    //    "date" is the cashier-typed invoice/payment day, and
    //    updateInvoiceNumberBySoaNumber later overwrites it with the invoice date,
    //    so it is both user-editable and self-contradictory. transDate is stamped
    //    server-side on save. COALESCE keeps rows whose trans_date predates the
    //    column from dropping out of the list.
    //
    // 2. school_year scopes the list to a school year. Unlike student_fees, this
    //    column defaults for every row (entity initializer plus NOT NULL DEFAULT),
    //    and the customer-fees-school-year.sql migration backfills the existing
    //    ones, so an exact match is safe and no untagged fallback is needed.
    @Query("SELECT f FROM CustomerFee f "
            + "WHERE (:search IS NULL OR :search = '' "
            + "       OR LOWER(f.customerName) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "       OR LOWER(f.soaNumber) LIKE LOWER(CONCAT('%', :search, '%'))) "
                + "AND (:feeType IS NULL OR LOWER(f.feeType) = LOWER(:feeType)) "
                + "AND (:schoolYear IS NULL OR f.schoolYear = :schoolYear) "
                + "AND (:startDate IS NULL OR COALESCE(f.transDate, f.date) >= :startDate) "
                + "AND (:endDate IS NULL OR COALESCE(f.transDate, f.date) <= :endDate) "
            + "ORDER BY f.id DESC")
            Page<CustomerFee> searchByFilters(
              @Param("search") String search,
              @Param("feeType") String feeType,
              @Param("schoolYear") String schoolYear,
                  @Param("startDate") LocalDate startDate,
                  @Param("endDate") LocalDate endDate,
              Pageable pageable);

    Page<CustomerFee> findByFrequency(String frequency, Pageable pageable);

    Page<CustomerFee> findByPaymentMethod(String paymentMethod, Pageable pageable);

    Page<CustomerFee> findByFeeType(String feeType, Pageable pageable);

    @Query("SELECT f FROM CustomerFee f WHERE f.date >= ?1 AND f.date <= ?2 ORDER BY f.id DESC")
    Page<CustomerFee> findByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable);

    Page<CustomerFee> findByUserKey(String userKey, Pageable pageable);

}