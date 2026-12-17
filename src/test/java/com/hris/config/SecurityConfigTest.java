package com.hris.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityConfigTest {

    @Test
    void testPasswordEncoderBean() {
        SecurityConfig config = new SecurityConfig(mock(org.springframework.security.core.userdetails.UserDetailsService.class), mock(DataSource.class));
        PasswordEncoder encoder = config.passwordEncoder();

        assertNotNull(encoder);
        assertTrue(encoder.matches("password", encoder.encode("password")));
    }

    @Test
    void testSecurityConfigInstantiation() {
        SecurityConfig config = new SecurityConfig(
                mock(org.springframework.security.core.userdetails.UserDetailsService.class),
                mock(DataSource.class)
        );
        assertNotNull(config);
    }
}
