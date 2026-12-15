package com.sms.main.people.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayrollAlphalistDTO {

    private String employeeName;

    private String taxIdNumber;

    private Double grossCompensationIncome;

    private Double nonTaxable13thMonthPay;

    private Double nonTaxableSSSPhilHealth;

    private Double nonTaxableDeMinimis;

    private Double taxable13thMonthPay;

    private Double taxableSalaries;

    private Double taxableIncome;

    private Double taxDue;

    private Double taxWithheld;

    private Double collectible;

    public PayrollAlphalistDTO() {
    }

    public PayrollAlphalistDTO(String employeeName, String taxIdNumber,
            Double grossCompensationIncome,
            Double nonTaxable13thMonthPay, Double nonTaxableSSSPhilHealth,
            Double nonTaxableDeMinimis, Double taxable13thMonthPay,
            Double taxableSalaries, Double taxableIncome,
            Double taxDue, Double taxWithheld, Double collectible) {
        this.employeeName = employeeName;
        this.taxIdNumber = taxIdNumber;
        this.grossCompensationIncome = grossCompensationIncome;
        this.nonTaxable13thMonthPay = nonTaxable13thMonthPay;
        this.nonTaxableSSSPhilHealth = nonTaxableSSSPhilHealth;
        this.nonTaxableDeMinimis = nonTaxableDeMinimis;
        this.taxable13thMonthPay = taxable13thMonthPay;
        this.taxableSalaries = taxableSalaries;
        this.taxableIncome = taxableIncome;
        this.taxDue = taxDue;
        this.taxWithheld = taxWithheld;
        this.collectible = collectible;
    }
}
