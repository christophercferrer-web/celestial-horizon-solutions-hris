package com.sms.main.academics.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

public class ClassSchedule {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;     

}