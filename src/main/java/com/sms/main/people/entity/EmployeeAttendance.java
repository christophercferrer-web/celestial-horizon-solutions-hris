package com.sms.main.people.entity;

import com.sms.main.students.entity.StudentAttendance;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// One attendance sheet per staff member per calendar month (year + month is
// the sheet key). Employee identity is denormalised when the sheet is created,
// exactly like StudentAttendance does with studentNumber/studentName/gender, so
// a historical sheet keeps showing who the row belonged to even if the account
// is renamed or removed later. Day columns d1..d31 hold P/A/L/H/S or blank.
@Getter
@Setter
@Entity
@Table(name = "employee_attendance")
public class EmployeeAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(name = "employee_number")
    private String employeeNumber;

    @Column(name = "employee_name")
    private String employeeName;

    private String gender;

    // Calendar year this sheet belongs to, e.g. 2026.
    private int year = LocalDate.now().getYear();

    private int month;

    private String d1;
    private String d2;
    private String d3;
    private String d4;
    private String d5;
    private String d6;
    private String d7;
    private String d8;
    private String d9;
    private String d10;
    private String d11;
    private String d12;
    private String d13;
    private String d14;
    private String d15;
    private String d16;
    private String d17;
    private String d18;
    private String d19;
    private String d20;
    private String d21;
    private String d22;
    private String d23;
    private String d24;
    private String d25;
    private String d26;
    private String d27;
    private String d28;
    private String d29;
    private String d30;
    private String d31;
}