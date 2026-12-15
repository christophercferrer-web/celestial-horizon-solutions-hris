package com.sms.main.governance.controller;

import com.sms.main.governance.dto.CurrentUserDTO;
import com.sms.main.governance.dto.LoginRequest;
import com.sms.main.governance.dto.RegisterRequest;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.service.AuthService;
import com.sms.main.shared.service.EmailService;
import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Duration REMEMBER_ME_DURATION = Duration.ofDays(7);

    private final AuthService authService;
    
    private final EmailService emailService;

    AuthController(AuthService authService, EmailService emailService) {
        this.authService = authService;
        this.emailService = emailService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }
    
    @PostMapping("/login")
        public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpSession session,
            HttpServletRequest servletRequest) {

        User user = authService.login(request);

        // 🔐 just add session
        session.setAttribute("email", user.getEmail());
        session.setAttribute("userId", user.getId());
        session.setAttribute("userKey", user.getUserKey());
        session.setAttribute("role", user.getRole().toString());
        session.setAttribute("firstName", user.getFirstName());
        session.setAttribute("middleName", user.getMiddleName());
        session.setAttribute("lastName", user.getLastName());
        session.setAttribute("address", user.getAddress());
        session.setAttribute("contact", user.getPhone());
        session.setAttribute("gender", user.getGender());
        session.setAttribute("isEmployee", user.getIsEmployee());

        if (request.isRememberMe()) {
            session.setMaxInactiveInterval((int) REMEMBER_ME_DURATION.toSeconds());
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, sessionCookie(session.getId(), REMEMBER_ME_DURATION, servletRequest.isSecure()))
                    .body("Login successful");
        }

        return ResponseEntity.ok("Login successful");
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session, HttpServletRequest servletRequest) {

        session.invalidate(); // 🔥 destroys all session data

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, sessionCookie("", Duration.ZERO, servletRequest.isSecure()))
                .body("Logged out successfully");
    }

    private String sessionCookie(String sessionId, Duration maxAge, boolean secure) {
        return ResponseCookie.from("JSESSIONID", sessionId)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build()
                .toString();
    }
    
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String email) {

        return ResponseEntity.ok(authService.getAllUsers(page, size, email));
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {

        String userKey = (String) session.getAttribute("userKey");
        String role = (String) session.getAttribute("role");
        Long userId = (Long) session.getAttribute("userId");
        String email = (String) session.getAttribute("email");
        String firstName = (String) session.getAttribute("firstName");
        String middleName = (String) session.getAttribute("middleName");
        String lastName = (String) session.getAttribute("lastName");
        String address = (String) session.getAttribute("address");
        String contact = (String) session.getAttribute("contact");
        String gender = (String) session.getAttribute("gender");
        Boolean isEmployee = (Boolean) session.getAttribute("isEmployee");
        String accountNumber = (String) session.getAttribute("accountNumber");
        if (userKey == null) {
            return ResponseEntity.status(401).body("Not logged in");
        }

        return ResponseEntity.ok(
            new CurrentUserDTO(userId, firstName, middleName, lastName, address, email, userKey, role, contact, gender, isEmployee, accountNumber)
        );
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(authService.forgotPassword(req.get("email")));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(
            authService.resetPassword(req.get("token"), req.get("newPassword"))
        );
    }
    
    @GetMapping("/test-email")
    public ResponseEntity<?> testEmail() {
        emailService.sendResetEmail("christophercferrer@gmail.com", "test123");
        return ResponseEntity.ok("Test email sent");
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyAccount(@RequestParam String token) {
        boolean verified = authService.verifyUser(token);
        if (verified) {
            return ResponseEntity.ok("Account verified successfully!");
        } else {
            return ResponseEntity.badRequest().body("Invalid or expired verification token.");
        }
    }
    
}