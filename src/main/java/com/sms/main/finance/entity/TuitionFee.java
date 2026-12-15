package com.sms.main.finance.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tuition_fee")
public class TuitionFee {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

	private String level;
    
    private String frequency;
    
    private Double payableAmount;
    
    private Double installmentAmount;
    
    private Double totalAmount;

}
