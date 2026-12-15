package com.sms.main.students.dto;

import java.time.LocalDateTime;

import lombok.Getter;

@Getter
public class StudentActivityListDTO {

    private final Long id;
    private final String studentNumber;
    private final String studentName;
    private final String level;
    private final String section;
    private final String activityType;
    private final String description;
    private final String notes;
    private final String location;
    private final String handledBy;
    private final String status;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final LocalDateTime activityDate;

    public StudentActivityListDTO(
            Long id,
            String studentNumber,
            String studentName,
            String level,
            String section,
            String activityType,
            String description,
            String notes,
            String location,
            String handledBy,
            String status,
            LocalDateTime startTime,
            LocalDateTime endTime,
            LocalDateTime activityDate) {
        this.id = id;
        this.studentNumber = studentNumber;
        this.studentName = studentName;
        this.level = level;
        this.section = section;
        this.activityType = activityType;
        this.description = description;
        this.notes = notes;
        this.location = location;
        this.handledBy = handledBy;
        this.status = status;
        this.startTime = startTime;
        this.endTime = endTime;
        this.activityDate = activityDate;
    }
}