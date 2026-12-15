package com.sms.main.governance.service;

import com.sms.main.governance.dto.LoginRequest;
import com.sms.main.governance.dto.RegisterRequest;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.repository.UserRepository;
import com.sms.main.shared.dto.PageResponse;
import com.sms.main.shared.service.EmailService;
import com.sms.main.shared.util.JwtUtil;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;
    
    private final JwtUtil jwtUtil;

    private final EmailService emailService;

    AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    public String register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return "Email already exists";
        }

        User user = new User();
        user.setUserKey(UUID.randomUUID().toString());
        user.setFirstName(request.getFirstName());
        user.setMiddleName(request.getMiddleName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setAddress(request.getAddress());
        user.setGender(request.getGender());

        // 🔑 Verification setup
        String token = UUID.randomUUID().toString();
        user.setVerificationToken(token);
        user.setVerified(false);

        userRepository.save(user);

        // 📧 Send verification email
        emailService.sendVerificationEmail(user.getEmail(), token);

        return "User registered successfully. Please check your email to verify your account.";
    }

    public boolean verifyUser(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        user.setVerified(true);
        user.setVerificationToken(null); // clear token after use
        userRepository.save(user);

        return true;
    }

    public User login(LoginRequest request) {
        User user = userRepository.findUserByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        if (!user.isVerified()) {
            throw new RuntimeException("Account not verified. Please check your email.");
        }

        return user;
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Page<User> getAllUsers(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size));
    }
    
    public String forgotPassword(String email) {

        User user = userRepository.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateResetToken(user.getEmail());

        emailService.sendResetEmail(user.getEmail(), token);

        return "Reset email sent";
    }
    
    public String resetPassword(String token, String newPassword) {

        if (!jwtUtil.isValid(token)) {
            throw new RuntimeException("Invalid or expired token");
        }

        String email = jwtUtil.extractEmail(token);

        User user = userRepository.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return "Password updated successfully";
    }

    public PageResponse<User> getAllUsers(int page, int size, String email) {
        PageRequest pageable = PageRequest.of(page, size);

        Page<User> userPage;
        if (email != null && !email.isBlank()) {
            userPage = userRepository.findByEmailContainingIgnoreCase(email, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        PageResponse<User> response = new PageResponse<>();
        response.setContent(userPage.getContent());
        response.setPageNumber(userPage.getNumber());
        response.setPageSize(userPage.getSize());
        response.setTotalElements(userPage.getTotalElements());
        response.setTotalPages(userPage.getTotalPages());

        return response;
    }
    
}