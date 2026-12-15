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

// Formal employee performance review records. Each review captures the
// reviewer, review period, rating, goals, and comments.
@Getter
@Setter
@Entity
@Table(name = "performance_evaluation")
public class PerformanceEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(name = "employee_number")
    private String employeeNumber;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "review_period")
    private String reviewPeriod; // e.g. "2026 Q1", "2026 Annual"

    @Column(name = "review_date")
    private LocalDate reviewDate;

    @Column(name = "reviewer")
    private String reviewer;

    @Column(name = "rating")
    private String rating; // e.g. Exceeds Expectations, Meets Expectations

    @Column(name = "goals", columnDefinition = "TEXT")
    private String goals;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "created_date", updatable = false)
    private LocalDate createdDate;
}