package com.sms.main.people.dto;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayrollEmployeeDTO {

    private Long userId;
    private String accountNumber;
    private String employeeNumber;
    private String employeeName;
    private Roles role;
    private String status;
    private Double basicSalary;
    private Double allowance;
    private Double sss;
    private Double philhealth;
    private Double pagibig;

    public PayrollEmployeeDTO(User user) {
        this.userId = user.getId();
        this.accountNumber = user.getAccountNumber();
        this.employeeNumber = user.getEmployeeNumber();
        this.employeeName = (user.getLastName() + ", " + user.getFirstName()).trim();
        this.role = user.getRole();
        this.status = user.getStatus();
        this.basicSalary = user.getBasicSalary();
        this.allowance = user.getAllowance();
        this.sss = user.getSss();
        this.philhealth = user.getPhilhealth();
        this.pagibig = user.getPagibig();
    }
}
