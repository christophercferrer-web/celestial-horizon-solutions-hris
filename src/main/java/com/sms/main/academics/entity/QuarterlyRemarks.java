package com.sms.main.academics.entity;

import com.sms.main.shared.entity.Section;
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
@Table(name = "remarks")
public class QuarterlyRemarks {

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

    // School year this remark belongs to, e.g. "2026-2027". Defaults to the
    // current school year so newly created rows are always tagged.
    private String schoolYear = "2026-2027";

    @Column(length = 500)
    private String remarks;

}