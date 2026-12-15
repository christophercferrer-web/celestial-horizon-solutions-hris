package com.sms.main.shared.dto;

import com.sms.main.people.dto.PayrollLineItemDTO;
import com.sms.main.people.entity.Payroll;
import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayslipDTO {

    private Long payrollId;
    private Long userId;
    private String employeeNumber;
    private String employeeName;
    private String position;
    private String salaryType;
    private LocalDate paymentDate;
    private String status;
    private Double grossPay;
    private Double taxAmount;
    private Double netPay;
    private List<PayrollLineItemDTO> lineItems;

    public PayslipDTO() {
    }

    public PayslipDTO(Payroll payroll, List<PayrollLineItemDTO> lineItems) {
        this.payrollId = payroll.getId();
        this.userId = payroll.getUserId();
        this.employeeNumber = payroll.getEmployeeNumber();
        this.employeeName = payroll.getEmployeeName();
        this.position = payroll.getPosition();
        this.salaryType = payroll.getSalaryType();
        this.paymentDate = payroll.getPaymentDate();
        this.status = payroll.getStatus();
        this.grossPay = payroll.getGrossPay();
        this.taxAmount = payroll.getTaxAmount();
        this.netPay = payroll.getNetPay();
        this.lineItems = lineItems;
    }
}
