package com.sms.main.governance.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
	
    private String email;
    
    private String password;

    private boolean rememberMe;

}