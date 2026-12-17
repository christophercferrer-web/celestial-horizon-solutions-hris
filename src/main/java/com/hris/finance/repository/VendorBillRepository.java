package com.hris.finance.repository;

import com.hris.finance.entity.VendorBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

import java.util.List;

public interface VendorBillRepository extends JpaRepository<VendorBill, Long>, JpaSpecificationExecutor<VendorBill> {
    Page<VendorBill> findByVendorNameContainingIgnoreCaseOrBillNumberContainingIgnoreCase(String vendorName, String billNumber, Pageable pageable);
    Page<VendorBill> findByStatusAndDueDateBefore(com.hris.finance.entity.VendorBill.BillStatus status, LocalDate date, Pageable pageable);
    boolean existsByBillNumber(String billNumber);
    List<VendorBill> findByStatus(com.hris.finance.entity.VendorBill.BillStatus status);

}