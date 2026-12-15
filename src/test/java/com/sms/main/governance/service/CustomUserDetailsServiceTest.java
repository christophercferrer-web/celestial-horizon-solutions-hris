package com.sms.main.governance.service;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private User createUser(String email, String password, Roles role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);
        return user;
    }

    @Test
    void testLoadUserByUsernameSuccess() {
        User user = createUser("john@example.com", "encodedPassword", Roles.GUARDIAN);
        when(userRepository.findUserByEmail("john@example.com")).thenReturn(Optional.of(user));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("john@example.com");

        assertThat(userDetails.getUsername()).isEqualTo("john@example.com");
        assertThat(userDetails.getPassword()).isEqualTo("encodedPassword");
        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_GUARDIAN");

        verify(userRepository).findUserByEmail("john@example.com");
    }

    @Test
    void testLoadUserByUsernameNotFound() {
        when(userRepository.findUserByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("missing@example.com"));

        verify(userRepository).findUserByEmail("missing@example.com");
    }

    @Test
    void testDeletedUserCannotBeLoaded() {
        User user = createUser("deleted@example.com", "encodedPassword", Roles.GUARDIAN);
        user.setStatus("DELETED");
        when(userRepository.findUserByEmail("deleted@example.com")).thenReturn(Optional.of(user));

        assertThrows(UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("deleted@example.com"));
    }
    
}