package com.sms.main.finance.repository;

import com.sms.main.finance.entity.CustomerInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

import java.util.List;

public interface CustomerInvoiceRepository extends JpaRepository<CustomerInvoice, Long>, JpaSpecificationExecutor<CustomerInvoice> {
    Page<CustomerInvoice> findByCustomerNameContainingIgnoreCaseOrInvoiceNumberContainingIgnoreCase(String customerName, String invoiceNumber, Pageable pageable);
    Page<CustomerInvoice> findByStatusAndDueDateBefore(com.sms.main.finance.entity.CustomerInvoice.InvoiceStatus status, LocalDate date, Pageable pageable);
    boolean existsByInvoiceNumber(String invoiceNumber);
    List<CustomerInvoice> findByStatus(com.sms.main.finance.entity.CustomerInvoice.InvoiceStatus status);
}