package com.sms.main.people.dto;

import com.sms.main.shared.dto.PayslipDTO;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

/**
 * Outcome of a payroll draft run.
 *
 * Carries the drafted payslips alongside the employees that had to be skipped, so
 * an incomplete compensation record cannot silently drop someone from a run
 * without the payroll officer being told.
 */
@Getter
@Setter
public class PayrollDraftResultDTO {

    private List<PayslipDTO> payslips;

    // Human-readable reasons, e.g. "Christopher Ferrer - basic salary is not set".
    private List<String> skippedEmployees;

    public PayrollDraftResultDTO(List<PayslipDTO> payslips, List<String> skippedEmployees) {
        this.payslips = payslips;
        this.skippedEmployees = skippedEmployees;
    }
}
