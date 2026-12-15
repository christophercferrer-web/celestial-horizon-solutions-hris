package com.sms.main.people.entity;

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

@Getter
@Setter
@Entity
@Table(name = "sca_loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long employeeId;

    private String employeeName;

    private String employeeNumber;

    private Double loanAmount;

    private Double amountPaid = 0.0;

    private Double remainingBalance = 0.0;

    private Double interestRate = 0.0;

    private LocalDate startDate;

    private LocalDate dueDate;

    private String reason;

    // Classification of the loan. Every record booked so far is an SCA loan, so
    // new rows default to it and the db/seed/sca-loans-loan-type.sql migration
    // backfills the rows that predate the column.
    @Column(columnDefinition = "VARCHAR(50) DEFAULT 'SCA'")
    private String loanType = "SCA";

    @Column(name = "loan_category", length = 50)
    private String loanCategory;

    private String status = "PENDING";

    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

}
