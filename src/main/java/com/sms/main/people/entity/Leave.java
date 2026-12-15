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

// One leave application per staff member. Employee identity is denormalised at
// creation time so a historical leave record keeps showing who it belonged to
// even if the account is renamed or removed later. Status flows PENDING ->
// APPROVED/REJECTED; an ADMIN can approve/reject through the Leave page.
@Getter
@Setter
@Entity
@Table(name = "employee_leave")
public class Leave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(name = "employee_number")
    private String employeeNumber;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "leave_type")
    private String leaveType; // e.g. SICK, VACATION, PERSONAL, EMERGENCY, MATERNITY, PATERNITY

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    private String reason;

    @Column(name = "applied_date")
    private LocalDate appliedDate;

    private String status; // PENDING, APPROVED, REJECTED

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "approved_date")
    private LocalDate approvedDate;
}