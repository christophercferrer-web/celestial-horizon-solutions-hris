package com.sms.main.governance.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userKey;

    private String firstName;

    private String middleName;

    private String lastName;

    @Column(name = "full_name")
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Roles role = Roles.GUARDIAN;

    private String address;

    private String phone;

    @Column(name = "gender")
    private String gender;

    @Column(name = "verified")
    private boolean verified = false;

    @Column(name = "verification_token")
    private String verificationToken;

    // Creation timestamp
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate = LocalDateTime.now();

    // Update timestamp
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @Column(name = "employee_number")
    private String employeeNumber;

    private String status = "ACTIVE";

    private Double basicSalary;

    private Double allowance;

    private Double sss;

    private Double philhealth;

    private Double pagibig;

    @Column(name = "is_employee")
    private Boolean isEmployee = false;

    private String accountNumber;

}
