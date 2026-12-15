package com.sms.main.academics.entity;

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
@Table(name = "quarter_grades")
public class QuarterGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String studentNumber;

    private String firstName;

    private String middleName;

    private String lastName;

    @Enumerated(EnumType.STRING)
    private Level level;

    @Enumerated(EnumType.STRING)
    private Section section;

    private String gender;

    @Enumerated(EnumType.STRING)
    private Quarter quarter;

    private String gmrc;

    private String english;

    private String filipino;

    private String math;

    private String science;

    private String ap;

    private String hele;

    private String mapeh;

    private String computer;

}