package com.sms.main.governance.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter	
public class RegisterRequest {
	
	private String email;

    private String password;

    private String phone;

    private String firstName;

    private String middleName;

    private String lastName;

    private String address;

	private String gender;

}