package com.sms.main.people.dto;

import com.sms.main.governance.entity.User;
import com.sms.main.governance.service.UserService;
import com.sms.main.people.entity.EmployeeDetails;
import lombok.Getter;
import lombok.Setter;

// Merged view of a staff account: identity/compensation columns from users
// plus the HR record from employee_details. Never exposes the password hash.
@Getter
@Setter
public class EmployeeDetailsDTO {

    private Long userId;
    private String employeeNumber;
    private String firstName;
    private String middleName;
    private String lastName;
    private String fullName;
    private String email;
    private String username;
    private String role;
    private String gender;
    private String phone;
    private String address;
    private Double basicSalary;
    private Double allowance;
    private String accountNumber;
    private String userStatus;
    private Boolean isEmployee;
    // Echoed back on save: UserService.updateUser always writes verified from
    // the payload, so the page must round-trip the current flag.
    private Boolean verified;
    // True when an employee_details row exists; lets the About Me page warn
    // when only the users-derived fields are populated.
    private Boolean hasDetailsRecord;

    // --- Government & Compliance IDs ---
    private String sssNumber;
    private String tinNumber;
    private String philhealthNumber;
    private String pagibigMidNumber;
    private String gsisNumber;

    // --- Employment details ---
    private String employmentStatus;
    private String dateHired;
    private String jobTitle;
    private String department;
    private String employmentType;
    private String workSchedule;
    private String salaryGrade;
    private String payrollFrequency;
    private String allowanceDetails;

    // --- Personal information ---
    private String dateOfBirth;
    private String civilStatus;
    private String nationality;
    private String emergencyContactName;
    private String emergencyContactNumber;
    private String dependents;

    // --- HR & Records ---
    private String educationalBackground;
    private String licensesCertifications;
    private String performanceEvaluations;
    private String leaveCredits;
    private String trainingRecords;
    private String disciplinaryRecords;
    private String separationDate;

    // --- Security & Access ---
    private String biometricId;

    public EmployeeDetailsDTO() {
    }

    public EmployeeDetailsDTO(User user, EmployeeDetails details) {
        this.userId = user.getId();
        this.employeeNumber = user.getEmployeeNumber();
        this.firstName = user.getFirstName();
        this.middleName = user.getMiddleName();
        this.lastName = user.getLastName();
        this.fullName = buildFullName(user);
        this.email = user.getEmail();
        this.username = user.getUserKey();
        this.role = user.getRole() != null ? user.getRole().name() : null;
        this.gender = user.getGender();
        this.phone = user.getPhone();
        this.address = user.getAddress();
        this.basicSalary = user.getBasicSalary();
        this.allowance = user.getAllowance();
        this.accountNumber = user.getAccountNumber();
        this.userStatus = user.getStatus();
        this.isEmployee = user.getIsEmployee();
        this.verified = user.isVerified();
        this.hasDetailsRecord = details != null;

        if (details != null) {
            this.sssNumber = details.getSssNumber();
            this.tinNumber = details.getTinNumber();
            this.philhealthNumber = details.getPhilhealthNumber();
            this.pagibigMidNumber = details.getPagibigMidNumber();
            this.gsisNumber = details.getGsisNumber();
            this.employmentStatus = details.getEmploymentStatus();
            this.dateHired = details.getDateHired();
            this.jobTitle = details.getJobTitle();
            this.department = details.getDepartment();
            this.employmentType = details.getEmploymentType();
            this.workSchedule = details.getWorkSchedule();
            this.salaryGrade = details.getSalaryGrade();
            this.payrollFrequency = details.getPayrollFrequency();
            this.allowanceDetails = details.getAllowanceDetails();
            this.dateOfBirth = details.getDateOfBirth();
            this.civilStatus = details.getCivilStatus();
            this.nationality = details.getNationality();
            this.emergencyContactName = details.getEmergencyContactName();
            this.emergencyContactNumber = details.getEmergencyContactNumber();
            this.dependents = details.getDependents();
            this.educationalBackground = details.getEducationalBackground();
            this.licensesCertifications = details.getLicensesCertifications();
            this.performanceEvaluations = details.getPerformanceEvaluations();
            this.leaveCredits = details.getLeaveCredits();
            this.trainingRecords = details.getTrainingRecords();
            this.disciplinaryRecords = details.getDisciplinaryRecords();
            this.separationDate = details.getSeparationDate();
            this.biometricId = details.getBiometricId();
        }
    }

    private static String buildFullName(User user) {
        // Display order requested for HR records: Last, First Middle.
        String last = trimToNull(user.getLastName());
        String first = trimToNull(user.getFirstName());
        String middle = trimToNull(user.getMiddleName());
        String head = String.join(", ", last, first).replaceAll(", $", "");
        return String.join(" ", head, middle).trim().replaceAll(" +", " ");
    }

    private static String trimToNull(String value) {
        if (value == null) return "";
        return value.trim();
    }
}
