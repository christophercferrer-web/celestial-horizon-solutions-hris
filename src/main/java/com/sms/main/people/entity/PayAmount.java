package com.sms.main.people.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "pay_amounts")
public class PayAmount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String level;
    
    private String payInterval;

    private Double payUponEnrollment;
    
    private Double installmentAmount;
    
    private Double totalAmount;
	
}