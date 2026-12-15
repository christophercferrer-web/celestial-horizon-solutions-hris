package com.sms.main.finance.dto;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class TuitionCalculationResult {
    private double totalExpenses;
    private double newTuition;
    private double percentIncrease;

    // The baseline this comparison was measured against: the per-student
    // tuition implied by the standing baseline record. Shown so the 0% case
    // is verifiable rather than merely asserted.
    private double baselineTuition;
    private boolean baselineFound;
}