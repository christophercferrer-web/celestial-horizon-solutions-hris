package com.sms.main.students.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "student_activities")
public class StudentActivity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_number", nullable = false)
    private String studentNumber;
    private String studentName;

    private String activityType;    // Clinic, Library, Guidance, Principal
    private String description;     // Reason or purpose
    private LocalDateTime activityDate = LocalDateTime.now();

    @Column(length = 2000)
    private String notes;

    // New fields
    private String location;        // e.g. "Clinic Room 2"
    private String handledBy;       // staff name
    private String status;          // Completed, Pending, Follow-up
    private String category;        // Medical, Academic, Behavioral
    private String referenceId;     // link to other records
    private String actionTaken;     // treatment, counseling, book issued
    private String severityLevel;   // for clinic cases

    // Timing fields
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    private int durationInMinutes;

    // School year this activity was filed under, e.g. "2026-2027". The activity
    // date says when it happened, not which academic year the record belongs to,
    // so without this a log kept across a year boundary would mix both years in a
    // single list. Defaults to the current school year so new rows are always tagged.
    private String schoolYear = "2026-2027";

}