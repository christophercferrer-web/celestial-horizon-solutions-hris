package com.sms.main.people.dto;

import com.sms.main.people.repository.PayrollSummaryProjection;
import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayrollSummaryDTO {

    private LocalDate paymentDate;

    private String salaryType;

    private String payPeriodLabel;

    private long employeeCount;

    private Double totalGrossPay;

    private Double totalTaxAmount;

    private Double totalNetPay;

    private String status;

    public PayrollSummaryDTO() {
    }

    public PayrollSummaryDTO(PayrollSummaryProjection projection) {
        this.paymentDate = projection.getPaymentDate();
        this.salaryType = projection.getSalaryType();
        this.payPeriodLabel = extractPayPeriodLabel(projection.getNotes());
        this.employeeCount = projection.getEmployeeCount();
        this.totalGrossPay = projection.getTotalGrossPay();
        this.totalTaxAmount = projection.getTotalTaxAmount();
        this.totalNetPay = projection.getTotalNetPay();
        this.status = projection.getStatus();
    }

    // Legacy runs prefixed the notes with a status phrase before the pay period
    // label ("Auto-generated payslip - ...", and briefly "Draft payslip - awaiting
    // release - ..."). Those prefixes are stripped so the label reads cleanly no
    // matter which format the row was written in.
    private static final List<String> NOTE_PREFIXES = List.of(
            "Draft payslip - awaiting release",
            "Auto-generated payslip"
    );

    private static String extractPayPeriodLabel(String notes) {
        if (notes == null || notes.isBlank()) {
            return "";
        }
        String trimmed = notes.trim();
        for (String prefix : NOTE_PREFIXES) {
            if (trimmed.toLowerCase().startsWith(prefix.toLowerCase())) {
                trimmed = trimmed.substring(prefix.length()).trim();
                if (trimmed.startsWith("-")) {
                    trimmed = trimmed.substring(1).trim();
                }
                break;
            }
        }
        return trimmed;
    }
}
