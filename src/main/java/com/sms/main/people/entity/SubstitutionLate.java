package com.sms.main.people.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "substitution_late", uniqueConstraints = {
        @UniqueConstraint(name = "uk_substitution_late_employee_month",
                columnNames = {"user_id", "calendar_year", "calendar_month"})
})
public class SubstitutionLate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "employee_number")
    private String employeeNumber;

    @Column(name = "employee_name")
    private String employeeName;

    @Column(name = "calendar_year", nullable = false)
    private int year;

    @Column(name = "calendar_month", nullable = false)
    private int month;

    private Integer d1;
    private Integer d2;
    private Integer d3;
    private Integer d4;
    private Integer d5;
    private Integer d6;
    private Integer d7;
    private Integer d8;
    private Integer d9;
    private Integer d10;
    private Integer d11;
    private Integer d12;
    private Integer d13;
    private Integer d14;
    private Integer d15;
    private Integer d16;
    private Integer d17;
    private Integer d18;
    private Integer d19;
    private Integer d20;
    private Integer d21;
    private Integer d22;
    private Integer d23;
    private Integer d24;
    private Integer d25;
    private Integer d26;
    private Integer d27;
    private Integer d28;
    private Integer d29;
    private Integer d30;
    private Integer d31;

    public Integer getMinutesForDay(int day) {
        return switch (day) {
            case 1 -> d1;
            case 2 -> d2;
            case 3 -> d3;
            case 4 -> d4;
            case 5 -> d5;
            case 6 -> d6;
            case 7 -> d7;
            case 8 -> d8;
            case 9 -> d9;
            case 10 -> d10;
            case 11 -> d11;
            case 12 -> d12;
            case 13 -> d13;
            case 14 -> d14;
            case 15 -> d15;
            case 16 -> d16;
            case 17 -> d17;
            case 18 -> d18;
            case 19 -> d19;
            case 20 -> d20;
            case 21 -> d21;
            case 22 -> d22;
            case 23 -> d23;
            case 24 -> d24;
            case 25 -> d25;
            case 26 -> d26;
            case 27 -> d27;
            case 28 -> d28;
            case 29 -> d29;
            case 30 -> d30;
            case 31 -> d31;
            default -> throw new IllegalArgumentException("Day must be between 1 and 31.");
        };
    }

    public void setMinutesForDay(int day, Integer minutes) {
        switch (day) {
            case 1 -> d1 = minutes;
            case 2 -> d2 = minutes;
            case 3 -> d3 = minutes;
            case 4 -> d4 = minutes;
            case 5 -> d5 = minutes;
            case 6 -> d6 = minutes;
            case 7 -> d7 = minutes;
            case 8 -> d8 = minutes;
            case 9 -> d9 = minutes;
            case 10 -> d10 = minutes;
            case 11 -> d11 = minutes;
            case 12 -> d12 = minutes;
            case 13 -> d13 = minutes;
            case 14 -> d14 = minutes;
            case 15 -> d15 = minutes;
            case 16 -> d16 = minutes;
            case 17 -> d17 = minutes;
            case 18 -> d18 = minutes;
            case 19 -> d19 = minutes;
            case 20 -> d20 = minutes;
            case 21 -> d21 = minutes;
            case 22 -> d22 = minutes;
            case 23 -> d23 = minutes;
            case 24 -> d24 = minutes;
            case 25 -> d25 = minutes;
            case 26 -> d26 = minutes;
            case 27 -> d27 = minutes;
            case 28 -> d28 = minutes;
            case 29 -> d29 = minutes;
            case 30 -> d30 = minutes;
            case 31 -> d31 = minutes;
            default -> throw new IllegalArgumentException("Day must be between 1 and 31.");
        }
    }
}
