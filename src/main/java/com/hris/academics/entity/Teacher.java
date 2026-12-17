package com.hris.academics.entity;

import com.hris.people.entity.PersonnelStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "teachers")
public class Teacher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String employeeNumber;

    @Enumerated(EnumType.STRING)
    private PersonnelStatus status;

    private String advisoryLevel;

    private String advisorySection;

}