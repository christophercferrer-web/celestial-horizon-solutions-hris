package com.sms.main.academics.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "inline_grades")
public class InlineGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentNumber;
    private String studentName;

    private String quarter;
    private Long subjectId;
    private String level;
    private String section;
    private Long teacherId;

    // Written Work Inputs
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

    private Double wwTotal;
    private Double wwPs;
    private Double wwWs;

    // Performance Tasks
    private Double pt1;
    private Double pt2;
    private Double pt3;
    private Double pt4;
    private Double pt5;

    private Double ptTotal;
    private Double ptPs;
    private Double ptWs;

    // Quarterly Assessment
    private Double qa;
    private Double qaps;
    private Double qaws;

    private Double initialGrade;
    private Double finalGrade;

}