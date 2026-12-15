package com.sms.main.governance.service;

import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findUserByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        if ("DELETED".equalsIgnoreCase(user.getStatus())) {
            throw new UsernameNotFoundException("User not found: " + email);
        }
        
        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPassword()) // must be encoded with BCrypt
            .roles(user.getRole().name())
            .build();
    }

}