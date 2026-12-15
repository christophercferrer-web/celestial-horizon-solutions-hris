package com.sms.main.people.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// Employee separation / offboarding records (resignation, termination,
// retirement). Tracks the separation type, effective date, exit clearance,
// and final settlement status.
@Getter
@Setter
@Entity
@Table(name = "employee_separation")
public class EmployeeSeparation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(name = "employee_number")
    private String employeeNumber;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "separation_type")
    private String separationType; // Resignation, Termination, Retirement

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "exit_clearance")
    private Boolean exitClearance = false;

    @Column(name = "final_settlement_status")
    private String finalSettlementStatus; // Pending, Paid, Partial

    @Column(name = "processed_by")
    private String processedBy;

    @Column(name = "created_date", updatable = false)
    private LocalDate createdDate;
}