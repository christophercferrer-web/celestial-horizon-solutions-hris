package com.sms.main.students.dto;

import com.sms.main.academics.entity.Level;
import com.sms.main.shared.entity.Section;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentAverageDTO {

    private String studentNumber;

    private String studentName;

    private String gender;

    private Level level; 
    
    private Section section;
    
    private Double averageGrade;

    public StudentAverageDTO(String studentNumber, String studentName, String gender,
                             Level level, Section section, Double averageGrade) {
        this.studentNumber = studentNumber;
        this.studentName = studentName;
        this.gender = gender;
        this.level = level;
        this.section = section;
        this.averageGrade = averageGrade;
    }

}