package com.sms.main.health.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Entity
public class StudentMedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentNumber;
    private String bloodType;

    @OneToMany(mappedBy = "studentMedicalRecord", cascade = CascadeType.ALL)
    @OrderBy("activityDate DESC")  // ensures newest activity is first
    private List<MedicalActivity> activities;

}