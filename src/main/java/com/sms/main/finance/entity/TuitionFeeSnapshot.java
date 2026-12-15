package com.sms.main.finance.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * A copy of one tuition_fee row as it stood immediately BEFORE a given
 * TuitionRequest was applied. Without this the previous tuition is lost the
 * moment the new increase is written, and the update cannot be reverted.
 */
@Getter
@Setter
@Entity
@Table(name = "tuition_fee_snapshot")
public class TuitionFeeSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The request whose application moved the table away from these values.
    private Long tuitionRequestId;

    private Long tuitionFeeId;

    private String level;

    private String frequency;

    private Double payableAmount;

    private Double installmentAmount;

    private Double totalAmount;

    private LocalDateTime capturedAt = LocalDateTime.now();

}