package com.sms.main.health.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class MedicalActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String performedBy;   // Nurse or Doctor name
    private String role;          // "NURSE" or "DOCTOR"
    private String activityType;  // e.g. "Check-up", "Vaccination"
    private String notes;
    private LocalDateTime activityDate;

    @ManyToOne
    @JoinColumn(name = "record_id")
    private StudentMedicalRecord studentMedicalRecord;

}
