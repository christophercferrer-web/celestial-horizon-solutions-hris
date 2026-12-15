package com.sms.main.people.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// HR record for a staff account. One row per user (user_id is unique); core
// identity/login/compensation fields stay on the users table, so this entity
// only carries the government IDs, employment details, personal extras, HR
// records and security identifiers that have no home elsewhere.
// Dates are stored as ISO yyyy-MM-dd strings for direct use with <input type="date">.
@Getter
@Setter
@Entity
@Table(name = "employee_details")
public class EmployeeDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", unique = true, nullable = false)
    private Long userId;

    // --- Government & Compliance IDs ---
    @Column(name = "sss_number")
    private String sssNumber;

    @Column(name = "tin_number")
    private String tinNumber;

    @Column(name = "philhealth_number")
    private String philhealthNumber;

    @Column(name = "pagibig_mid_number")
    private String pagibigMidNumber;

    @Column(name = "gsis_number")
    private String gsisNumber;

    // --- Employment details ---
    // probationary / regular / contractual / resigned / retired
    @Column(name = "employment_status")
    private String employmentStatus;

    @Column(name = "date_hired")
    private String dateHired;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "department")
    private String department;

    // full-time / part-time / casual
    @Column(name = "employment_type")
    private String employmentType;

    @Column(name = "work_schedule")
    private String workSchedule;

    @Column(name = "salary_grade")
    private String salaryGrade;

    // monthly / semi-monthly / weekly
    @Column(name = "payroll_frequency")
    private String payrollFrequency;

    // Descriptive allowance breakdown (transport, meal, etc.). The numeric
    // allowance amount used by payroll lives on users.allowance.
    @Column(name = "allowance_details", columnDefinition = "TEXT")
    private String allowanceDetails;

    // --- Personal information (beyond what users already stores) ---
    @Column(name = "date_of_birth")
    private String dateOfBirth;

    @Column(name = "civil_status")
    private String civilStatus;

    @Column(name = "nationality")
    private String nationality;

    @Column(name = "emergency_contact_name")
    private String emergencyContactName;

    @Column(name = "emergency_contact_number")
    private String emergencyContactNumber;

    @Column(name = "dependents", columnDefinition = "TEXT")
    private String dependents;

    // --- HR & Records ---
    @Column(name = "educational_background", columnDefinition = "TEXT")
    private String educationalBackground;

    @Column(name = "licenses_certifications", columnDefinition = "TEXT")
    private String licensesCertifications;

    @Column(name = "performance_evaluations", columnDefinition = "TEXT")
    private String performanceEvaluations;

    @Column(name = "leave_credits", columnDefinition = "TEXT")
    private String leaveCredits;

    @Column(name = "training_records", columnDefinition = "TEXT")
    private String trainingRecords;

    @Column(name = "disciplinary_records", columnDefinition = "TEXT")
    private String disciplinaryRecords;

    @Column(name = "separation_date")
    private String separationDate;

    // --- Security & Access ---
    @Column(name = "biometric_id")
    private String biometricId;

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
}
