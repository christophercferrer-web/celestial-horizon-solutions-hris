package com.sms.main.students.entity;

import com.sms.main.governance.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Period;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Getter
@Setter
@Entity
@Table(name = "students")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Student {

    // 🔑 Primary identifiers
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String lrn;

    private String studentNumber;

    // 👤 Personal information
    private String firstName;
    private String middleName;
    private String lastName;
    private LocalDate birthDate;
    private String birthPlace;
    private String gender;
    private String citizenship;
    private String religion;
    private String address;

    @Column(length = 500)
    private String aboutMe;

    // 👪 Family / guardian details
    private String fathersName;
    private String mothersName;
    private String guardianName;
    private String guardianContact;

    // 🏫 Academic details
    private String level;
    private String section;
    private String schoolYear = "2026-2027";
    private String schoolLastAttended;

    // 📌 Enrollment status
    @Enumerated(EnumType.STRING)
    private EnrollmentStatus status = EnrollmentStatus.CREATED;

    private boolean newStudent;

    private boolean returningStudent;

    // 🔒 User association
    private String userKey;

    // 🖼️ Media paths
    private String imagePath;
    private String coverPath;

    private Boolean enableQ1;
    private Boolean enableQ2;
    private Boolean enableQ3;
    private Boolean enableQ4;

    // 🧮 Compute age dynamically
    public int getAge() {
        if (birthDate == null) {
            return 0;
        }
        return Period.between(birthDate, LocalDate.now()).getYears();
    }
    
}