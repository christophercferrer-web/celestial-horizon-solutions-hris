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

// Individual line from a bank statement, matched or unmatched to journal entries.
@Getter
@Setter
@Entity
@Table(name = "bank_statement_lines")
public class BankStatementLine {

    public enum MatchStatus { UNMATCHED, MATCHED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bank_account_id", nullable = false)
    private Long bankAccountId;

    @Column(name = "bank_account_name", length = 100)
    private String bankAccountName;

    @Column(name = "statement_date", nullable = false)
    private LocalDate statementDate;

    @Column(name = "description", length = 200)
    private String description;

    @Column(name = "reference_code", length = 100)
    private String referenceCode; // cheque number, transfer ref, etc.

    @Column(name = "debit_amount", precision = 19, scale = 2)
    private BigDecimal debitAmount = BigDecimal.ZERO; // money in

    @Column(name = "credit_amount", precision = 19, scale = 2)
    private BigDecimal creditAmount = BigDecimal.ZERO; // money out

    @Enumerated(EnumType.STRING)
    @Column(name = "match_status", nullable = false, length = 12)
    private MatchStatus matchStatus = MatchStatus.UNMATCHED;

    @Column(name = "journal_entry_id")
    private Long journalEntryId; // linked journal entry if matched

    @Column(name = "matched_date")
    private LocalDate matchedDate;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();
}