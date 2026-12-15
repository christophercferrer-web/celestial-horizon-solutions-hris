package com.sms.main.academics.entity;

import com.sms.main.shared.entity.Section;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InitialGrade {

    private Long teacherId;

    private String studentNumber;

    private String studentName;

    private String gender;

    private Long subjectId;

    private String subject;

    @Enumerated(EnumType.STRING)
    private Level level;

    @Enumerated(EnumType.STRING)
    private Section section;

    @Enumerated(EnumType.STRING)
    private Quarter quarter;

    // School year these initial grades belong to, e.g. "2026-2027". This record
    // is a read-only projection of the grades table, so the value is carried over
    // from the underlying grade rows rather than stored on its own.
    private String schoolYear = "2026-2027";

    private String q1Grade;

    private String q2Grade;

    private String q3Grade;

    private String q4Grade;

    private String generalAverage;

}
