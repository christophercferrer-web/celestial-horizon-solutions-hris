package com.sms.main.people.dto;

import lombok.Getter;
import lombok.Setter;

// Request body for PUT /api/employee-details/me (About Me "Edit My Details").
// Only the self-editable subset is present here; anything else the employee
// sends (employment status, dates, salary, evaluations, role...) is ignored
// by design, since the update path never reads it.
@Getter
@Setter
public class EmployeeSelfUpdateDTO {

    // users-owned fields
    private String firstName;
    private String middleName;
    private String lastName;
    private String gender;
    private String phone;
    private String address;
    private String accountNumber;

    // employee_details-owned fields
    private String sssNumber;
    private String tinNumber;
    private String philhealthNumber;
    private String pagibigMidNumber;
    private String gsisNumber;
    private String dateOfBirth;
    private String civilStatus;
    private String nationality;
    private String emergencyContactName;
    private String emergencyContactNumber;
    private String dependents;
    private String allowanceDetails;
    private String educationalBackground;
    private String licensesCertifications;
    private String trainingRecords;
}
