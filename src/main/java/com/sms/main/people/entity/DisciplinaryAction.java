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

// Formal disciplinary action records (warnings, hearings, actions taken).
// Each record captures the employee, type of action, date, and details.
@Getter
@Setter
@Entity
@Table(name = "disciplinary_action")
public class DisciplinaryAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(name = "employee_number")
    private String employeeNumber;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "action_type")
    private String actionType; // e.g. Verbal Warning, Written Warning, Suspension, Termination

    @Column(name = "action_date")
    private LocalDate actionDate;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @Column(name = "recorded_by")
    private String recordedBy;

    @Column(name = "created_date", updatable = false)
    private LocalDate createdDate;
}