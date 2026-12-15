package com.sms.main.finance.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// One journal entry per financial transaction. Each entry has a header
// (date, reference, memo) and two or more JournalLine rows that must balance
// (sum of debits = sum of credits). Entries are never hard-deleted once
// posted; they are voided (status → VOID) to preserve the audit trail.
// referenceType identifies which module originated the transaction so the
// entry can be traced back to its source record.
@Getter
@Setter
@Entity
@Table(name = "journal_entries")
public class JournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entry_number", unique = true, nullable = false, length = 30)
    private String entryNumber;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(name = "reference_type", length = 30)
    private String referenceType; // STUDENT_FEE, CUSTOMER_FEE, POS, PAYROLL, LOAN, ASSET, MANUAL

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "reference_code", length = 100)
    private String referenceCode; // SOA number, invoice number, etc.

    @Column(length = 500)
    private String memo;

    @Column(name = "total_debit", precision = 19, scale = 2)
    private BigDecimal totalDebit;

    @Column(name = "total_credit", precision = 19, scale = 2)
    private BigDecimal totalCredit;

    @Column(nullable = false, length = 20)
    private String status = "POSTED"; // POSTED, VOID

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();
}
