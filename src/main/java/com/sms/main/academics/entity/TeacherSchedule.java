package com.sms.main.academics.entity;

import com.sms.main.shared.entity.Section;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "teacher_schedule")
public class TeacherSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long teacherId;

    private LocalTime startTime;

    private LocalTime endTime;

    private int durationInMinutes;

    private String subjectId;

    private String subjectName;

    private String activity;

    private int dayOfWeek;

    @Enumerated(EnumType.STRING)
    private Level level;

    @Enumerated(EnumType.STRING)
    private Section section;

    // School year this schedule belongs to, e.g. "2026-2027". Defaults to the
    // current school year so newly created rows are always tagged. A schedule is
    // a recurring weekly pattern rather than a dated event, so created_date cannot
    // say which academic year it was built for -- without this, a timetable kept
    // across year boundaries would mix both years in one list.
    private String schoolYear = "2026-2027";

    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    // Update timestamp
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

}