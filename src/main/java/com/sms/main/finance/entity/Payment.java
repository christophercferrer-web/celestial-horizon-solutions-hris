package com.sms.main.finance.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// Outgoing payment (cheque, transfer, cash) linked to vendor bills and/or customer invoices.
@Getter
@Setter
@Entity
@Table(name = "payments")
public class Payment {

    public enum PaymentMethod { CASH, CHEQUE, BANK_TRANSFER, ONLINE }
    public enum PaymentStatus { DRAFT, POSTED, VOID }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_number", unique = true, nullable = false, length = 30)
    private String paymentNumber;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Column(name = "reference_code", length = 100)
    private String referenceCode; // cheque number, transfer reference

    @Column(name = "payee_name", length = 100)
    private String payeeName;

    @Column(name = "payee_type", length = 20)
    private String payeeType; // VENDOR, CUSTOMER, OTHER

    @Column(name = "payee_id")
    private Long payeeId;

    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "bank_account_id")
    private Long bankAccountId;

    @Column(name = "bank_account_name", length = 100)
    private String bankAccountName;

    @Column(length = 500)
    private String memo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private PaymentStatus status = PaymentStatus.DRAFT;

    @Column(name = "journal_entry_id")
    private Long journalEntryId; // links to posted journal entry

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
}