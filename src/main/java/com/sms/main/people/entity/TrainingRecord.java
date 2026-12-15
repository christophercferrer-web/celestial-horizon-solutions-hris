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

// Employee training and certification records. Tracks seminars, programs,
// certification expiry dates, and supporting details.
@Getter
@Setter
@Entity
@Table(name = "training_record")
public class TrainingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(name = "employee_number")
    private String employeeNumber;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "training_name")
    private String trainingName;

    @Column(name = "training_provider")
    private String trainingProvider;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "certification_expiry")
    private LocalDate certificationExpiry;

    @Column(name = "hours")
    private Integer hours;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @Column(name = "created_date", updatable = false)
    private LocalDate createdDate;
}