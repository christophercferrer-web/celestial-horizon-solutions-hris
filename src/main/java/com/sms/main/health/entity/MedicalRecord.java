package com.sms.main.health.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "medical_record")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentNumber;

    private String bloodType;
    private String presentIllness;
    private String presentMedication;

    // Immunizations
    private boolean bcg;
    private boolean dpt;
    private boolean measles;
    private boolean oralPolio;
    private boolean hepatitisA;
    private boolean hepatitisB;
    private boolean pneumonia;
    private boolean flu;
    private boolean covid19firstDose;
    private boolean covid19secondDose;
    private boolean covid19thirdDose;
    private boolean others;
    private String othersDetails;

    // Allergies
    private boolean foodAllergic;
    private String foodAllergies;
    private boolean medicineAllergic;
    private String medicineAllergies;
    private boolean asthma;
    private boolean uti;
    private boolean noseBleeding;
    private boolean fainting;
    private boolean bloodDisorder;
    private boolean epilepsy;
    private boolean convulsion;
    private boolean eyeSightProblem;
    private boolean headacheMigraine;
    private boolean heartDisease;
    private boolean menstrualProblem;

    // Medicines
    private boolean tempraSyrup;
    private boolean biogesicSyrup;
    private boolean cetrrizineSyrup;
    private boolean guaifenesinSyrup;
    private boolean salbutamolSyrup;
    private boolean buscopanTablet;
    private boolean kremilsTablet;
    private boolean bonamineTablet;
    private boolean betadineSolution;
    private boolean vicksVaporub;
    private boolean omegaPainKiller;
    private boolean calmoseptineOintment;
    private boolean visineEyeDrop;
    private boolean eyeMoEyeDrop;

}