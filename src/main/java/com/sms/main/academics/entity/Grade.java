package com.sms.main.academics.entity;

import com.sms.main.shared.entity.Section;
import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "grades")
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    // School year this grade belongs to, e.g. "2026-2027". Defaults to the
    // current school year so newly created rows are always tagged.
    private String schoolYear = "2026-2027";

    private String descriptor;

    private Double ww1;
    private Double ww2;
    private Double ww3;
    private Double ww4;
    private Double ww5;
    private Double ww6;
    private Double ww7;
    private Double ww8;
    private Double ww9;
    private Double ww10;

    private Double wwtotal;

    private Double wwps;

    @Column(precision = 10, scale = 2)
    private BigDecimal wwws;

    private Double pt1;
    private Double pt2;
    private Double pt3;
    private Double pt4;
    private Double pt5;

    private Double pttotal;

    private Double ptps;

    @Column(precision = 10, scale = 2)
    private BigDecimal ptws;

    private Double qa;
    private Double qaps;

    @Column(precision = 10, scale = 2)
    private BigDecimal qaws;

    @Column(precision = 10, scale = 2)
    private BigDecimal initialGrade;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal finalGrade;

}