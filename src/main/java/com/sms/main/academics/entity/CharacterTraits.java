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
@Table(name = "traits")
public class CharacterTraits {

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

    // School year these traits belong to, e.g. "2026-2027". Defaults to the
    // current school year so newly created rows are always tagged.
    private String schoolYear = "2026-2027";

    private String traits1;

    private String traits2;

    private String traits3;

    private String traits4;

}