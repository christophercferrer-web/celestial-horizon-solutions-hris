package com.sms.main.governance.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CurrentUserDTO {

    private final Long id;

    private final String firstName;

    private final String middleName;

    private final String lastName;

    private final String address;

    private final String email;

    private final String userKey;

    private final String role;

    private final String contact;

    private final String gender;

    private final Boolean isEmployee;

    private final String accountNumber;

    public CurrentUserDTO(Long id, 
        String firstName, 
        String middleName, 
        String lastName, 
        String address, 
        String email, 
        String userKey, 
        String role, 
        String contact, 
        String gender, 
        Boolean isEmployee, 
        String accountNumber) {
        this.id = id;
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.address = address;
        this.email = email;
        this.userKey = userKey;
        this.role = role;
        this.contact = contact;
        this.gender = gender;
        this.isEmployee = isEmployee;
        this.accountNumber = accountNumber;
    }
    
}