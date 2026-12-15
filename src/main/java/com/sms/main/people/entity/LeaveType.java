package com.sms.main.people.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// Master data for leave types (SICK, VACATION, PERSONAL, etc.) and their
// annual credit entitlement. Used by the Leave Types & Credits page and
// referenced by leave applications.
@Getter
@Setter
@Entity
@Table(name = "leave_type")
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "leave_type", unique = true, nullable = false)
    private String leaveType; // e.g. SICK, VACATION, PERSONAL, EMERGENCY

    @Column(name = "description")
    private String description; // e.g. Sick Leave, Vacation Leave

    @Column(name = "annual_credits")
    private Integer annualCredits; // default days credited per year

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}