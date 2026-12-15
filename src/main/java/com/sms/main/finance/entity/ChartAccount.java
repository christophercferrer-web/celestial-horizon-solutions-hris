package com.sms.main.finance.entity;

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

// One row per account in the school's chart of accounts. Accounts are the
// building blocks of every journal entry: each line references an account by
// code. The standard types (ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE) drive
// the financial reports — Trial Balance groups by type, Income Statement
// compares REVENUE vs EXPENSE, and Balance Sheet compares ASSET vs
// LIABILITY + EQUITY. parentCode supports sub-accounts (e.g. 1000 Cash on
// Hand under 1000 Cash).
@Getter
@Setter
@Entity
@Table(name = "chart_of_accounts")
public class ChartAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_code", unique = true, nullable = false, length = 20)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false)
    private AccountType accountType;

    @Column(name = "parent_code", length = 20)
    private String parentCode;

    @Column(name = "is_active")
    private Boolean isActive = true;

    private String description;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
}
