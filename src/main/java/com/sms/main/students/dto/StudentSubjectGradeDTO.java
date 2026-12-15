package com.sms.main.students.dto;

import com.sms.main.academics.entity.Level;
import com.sms.main.academics.entity.Quarter;
import com.sms.main.shared.entity.Section;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentSubjectGradeDTO {
    
    private String studentNumber;
    private String studentName;
    private String gender;
    private Level level;
    private Section section;
    private Quarter quarter;
    private Long subjectId;
    private String subject;
    private Double averageGrade;
    private String descriptor;

    public StudentSubjectGradeDTO(String studentNumber, String studentName, String gender,
                                  Level level, Section section, Quarter quarter,
                                  Long subjectId, String subject, Double averageGrade) {
        this.studentNumber = studentNumber;
        this.studentName = studentName;
        this.gender = gender;
        this.level = level;
        this.section = section;
        this.quarter = quarter;
        this.subjectId = subjectId;
        this.subject = subject;
        this.averageGrade = averageGrade;
    }

    public StudentSubjectGradeDTO(String studentNumber, String studentName, String gender,
                                  Level level, Section section, Quarter quarter,
                                  Long subjectId, String subject, Double averageGrade,
                                  String descriptor) {
        this(studentNumber, studentName, gender, level, section, quarter,
                subjectId, subject, averageGrade);
        this.descriptor = descriptor;
    }

}