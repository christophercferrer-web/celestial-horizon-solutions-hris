package com.sms.main.finance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "tuition_requests") // custom table name
@Getter
@Setter
public class TuitionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;   // Hibernate will auto-generate this

    private double oldTuition;
    private int studentCount;

    // Personnel
    private double salariesWages;
    private double professionalFees;
    private double sssPremiums;
    private double philHealth;
    private double pagIbig;
    private double retirement;

    // Facilities & Operations
    private double rental;
    private double repairsMaintenance;
    private double security;
    private double insurance;

    // Utilities
    private double electricityWater;
    private double communications;

    // Educational Costs
    private double supplies;
    private double printingCost;
    private double booksCost;
    private double miscCost;
    private double costOfMiscellaneous;

    // Regulatory
    private double taxesLicenses;
    private double subscriptions;

    // Other
    private double transportation;
    private double representation;
    private double charitableContribution;
    private double capitalExpenditures;

    // Metadata (calculated when applied)
    private double totalExpenses;
    private double newTuition;
    private double percentIncrease;
    private LocalDateTime appliedAt;

    // Set when this update, and every update applied after it, is undone by a
    // revert. The row is kept for the audit trail but no longer counts as the
    // state in effect, so it is skipped when resolving the baseline.
    private LocalDateTime revertedAt;
    
}