package com.sms.main.people.entity;

import com.sms.main.academics.entity.Teacher;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// Master data for job positions (e.g. Teacher, Registrar, Cashier, Secretary).
@Getter
@Setter
@Entity
@Table(name = "job_position")
public class JobPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "position_code", unique = true, nullable = false)
    private String positionCode;

    @Column(name = "position_title", nullable = false)
    private String positionTitle;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}