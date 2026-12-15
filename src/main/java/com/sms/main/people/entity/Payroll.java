package com.sms.main.people.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
@Table(name = "payroll")
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String employeeNumber;

    private String employeeName;

    private String position;

    private String salaryType;

    private Double amount;

    private Double grossPay;

    private Double taxAmount;

    private Double netPay;

    private LocalDate paymentDate;

    private String status;

    // Set when the payroll is released to employees. Null while the row is still
    // a draft awaiting review.
    private LocalDateTime publishedAt;

    private String notes;
}
