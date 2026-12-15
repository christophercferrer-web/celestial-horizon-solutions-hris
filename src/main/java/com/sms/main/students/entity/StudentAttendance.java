package com.sms.main.students.entity;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.shared.entity.Section;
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
@Table(name = "student_attendance")
public class StudentAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long teacherId;

    private String studentNumber;

    private String studentName;

    private String gender;

    @Enumerated(EnumType.STRING)
    private Level level;

    @Enumerated(EnumType.STRING)
    private Section section;

    @Enumerated(EnumType.STRING)
    private Quarter quarter;

    // School year this attendance record belongs to, e.g. "2026-2027". Defaults
    // to the current school year so newly created rows are always tagged.
    private String schoolYear = "2026-2027";

    private int month;

    private String d1;
    private String d2;
    private String d3;
    private String d4;
    private String d5;
    private String d6;
    private String d7;
    private String d8;
    private String d9;
    private String d10;
    private String d11;
    private String d12;
    private String d13;
    private String d14;
    private String d15;
    private String d16;
    private String d17;
    private String d18;
    private String d19;
    private String d20;
    private String d21;
    private String d22;
    private String d23;
    private String d24;
    private String d25;
    private String d26;
    private String d27;
    private String d28;
    private String d29;
    private String d30;
    private String d31;

}