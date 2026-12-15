package com.sms.main.governance.service;

import com.sms.main.governance.dto.LoginRequest;
import com.sms.main.governance.dto.RegisterRequest;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.shared.service.EmailService;
import com.sms.main.shared.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterSuccess() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("john@example.com");
        req.setFirstName("John");
        req.setLastName("Doe");
        req.setPhone("1234567890");
        req.setPassword("secret");
        req.setAddress("123 Street");
        req.setGender("Male");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("encodedSecret");

        String result = authService.register(req);

        assertThat(result)
            .isEqualTo("User registered successfully. Please check your email to verify your account.");
        verify(userRepository).save(any(User.class));
        verify(emailService).sendVerificationEmail(eq("john@example.com"), anyString());
    }

    @Test
    void testVerifyUserSuccess() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setVerificationToken("token123");
        user.setVerified(false);

        when(userRepository.findByVerificationToken("token123")).thenReturn(Optional.of(user));

        boolean result = authService.verifyUser("token123");

        assertThat(result).isTrue();
        assertThat(user.isVerified()).isTrue();
        assertThat(user.getVerificationToken()).isNull();
        verify(userRepository).save(user);
    }

    @Test
    void testVerifyUserInvalidToken() {
        when(userRepository.findByVerificationToken("badToken")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.verifyUser("badToken"));
    }

    @Test
    void testRegisterEmailAlreadyExists() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("john@example.com");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        String result = authService.register(req);

        assertThat(result).isEqualTo("Email already exists");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLoginSuccess() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPassword("encodedSecret");
        user.setVerified(true); 

        LoginRequest req = new LoginRequest();
        req.setEmail("john@example.com");
        req.setPassword("secret");

        when(userRepository.findUserByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "encodedSecret")).thenReturn(true);

        User result = authService.login(req);

        assertThat(result).isEqualTo(user);
    }

    @Test
    void testLoginUserNotFound() {
        LoginRequest req = new LoginRequest();
        req.setEmail("missing@example.com");
        req.setPassword("secret");

        when(userRepository.findUserByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.login(req));
    }

    @Test
    void testLoginInvalidPassword() {
        User user = new User();
        user.setEmail("john@example.com");
        user.setPassword("encodedSecret");

        LoginRequest req = new LoginRequest();
        req.setEmail("john@example.com");
        req.setPassword("wrong");

        when(userRepository.findUserByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encodedSecret")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> authService.login(req));
    }

    @Test
    void testForgotPassword() {
        User user = new User();
        user.setEmail("john@example.com");

        when(userRepository.findUserByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generateResetToken("john@example.com")).thenReturn("token123");

        String result = authService.forgotPassword("john@example.com");

        assertThat(result).isEqualTo("Reset email sent");
        verify(emailService).sendResetEmail("john@example.com", "token123");
    }

    @Test
    void testResetPasswordSuccess() {
        User user = new User();
        user.setEmail("john@example.com");

        when(jwtUtil.isValid("token123")).thenReturn(true);
        when(jwtUtil.extractEmail("token123")).thenReturn("john@example.com");
        when(userRepository.findUserByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newSecret")).thenReturn("encodedNewSecret");

        String result = authService.resetPassword("token123", "newSecret");

        assertThat(result).isEqualTo("Password updated successfully");
        verify(userRepository).save(user);
        assertThat(user.getPassword()).isEqualTo("encodedNewSecret");
    }

    @Test
    void testResetPasswordInvalidToken() {
        when(jwtUtil.isValid("badToken")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> authService.resetPassword("badToken", "newSecret"));
    }

}