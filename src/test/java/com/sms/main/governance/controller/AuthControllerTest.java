package com.sms.main.governance.controller;

import com.sms.main.governance.dto.LoginRequest;
import com.sms.main.governance.dto.RegisterRequest;
import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import com.sms.main.governance.service.AuthService;
import com.sms.main.shared.service.EmailService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @MockBean
    private EmailService emailService;

    @Test
    void testRegister() throws Exception {
        Mockito.when(authService.register(any(RegisterRequest.class)))
               .thenReturn("User registered successfully");

        String json = """
            {
              "firstName":"John",
              "lastName":"Doe",
              "email":"john@example.com",
              "phone":"1234567890",
              "password":"secret",
              "address":"123 Street",
              "gender":"Male"
            }
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully"));
    }

    @Test
    void testLogin() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setEmail("john@example.com");
        user.setUserKey("abc123");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setAddress("123 Street");
        user.setPhone("1234567890");
        user.setGender("Male");
        user.setRole(Roles.GUARDIAN);

        Mockito.when(authService.login(any(LoginRequest.class))).thenReturn(user);

        String json = """
            {
              "email":"john@example.com",
              "password":"secret"
            }
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("Login successful"))
                .andExpect(request().sessionAttribute("email", "john@example.com"))
                .andExpect(request().sessionAttribute("userId", 1L))
                .andExpect(request().sessionAttribute("userKey", "abc123"))
                .andExpect(request().sessionAttribute("role", "GUARDIAN"))
                .andExpect(request().sessionAttribute("firstName", "John"))
                .andExpect(request().sessionAttribute("lastName", "Doe"));

        Mockito.verify(authService, Mockito.times(1)).login(any(LoginRequest.class));
    }

    @Test
    void testLoginWithRememberMePersistsSessionForSevenDays() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setEmail("john@example.com");
        user.setUserKey("abc123");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setRole(Roles.GUARDIAN);

        when(authService.login(any(LoginRequest.class))).thenReturn(user);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "email":"john@example.com",
                      "password":"secret",
                      "rememberMe":true
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("JSESSIONID=")))
                .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("Max-Age=604800")))
                .andExpect(request().sessionAttribute("userKey", "abc123"));
    }

    @Test
    void testGetCurrentUserNotLoggedIn() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Not logged in"));
    }

    @Test
    void testGetCurrentUserLoggedIn() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                .sessionAttr("userKey", "abc123")
                .sessionAttr("role", "GUARDIAN")
                .sessionAttr("userId", 1L)
                .sessionAttr("email", "john@example.com")
                .sessionAttr("firstName", "John")
                .sessionAttr("middleName", "M")
                .sessionAttr("lastName", "Doe")
                .sessionAttr("address", "123 Street")
                .sessionAttr("contact", "1234567890")
                .sessionAttr("gender", "Male")
                .sessionAttr("isEmployee", true)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.userKey").value("abc123"))
                .andExpect(jsonPath("$.role").value("GUARDIAN"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.isEmployee").value(true));
    }

    @Test
    void testLogout() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(content().string("Logged out successfully"));
    }

    @Test
    void testForgotPassword() throws Exception {
        Mockito.when(authService.forgotPassword(eq("john@example.com")))
               .thenReturn("Reset email sent");

        String json = """
            { "email":"john@example.com" }
            """;

        mockMvc.perform(post("/api/auth/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("Reset email sent"));
    }

    @Test
    void testResetPassword() throws Exception {
        Mockito.when(authService.resetPassword(eq("token123"), eq("newSecret")))
               .thenReturn("Password updated successfully");

        String json = """
            { "token":"token123", "newPassword":"newSecret" }
            """;

        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("Password updated successfully"));
    }

    @Test
    void testTestEmail() throws Exception {
        mockMvc.perform(get("/api/auth/test-email"))
                .andExpect(status().isOk())
                .andExpect(content().string("Test email sent"));
    }

    @Test
    void testVerifyAccountSuccess() throws Exception {
        when(authService.verifyUser("validToken")).thenReturn(true);

        mockMvc.perform(get("/api/auth/verify")
                .param("token", "validToken")
                .accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isOk())
                .andExpect(content().string("Account verified successfully!"));
    }

    @Test
    void testVerifyAccountInvalidToken() throws Exception {
        when(authService.verifyUser("badToken")).thenReturn(false);

        mockMvc.perform(get("/api/auth/verify")
                .param("token", "badToken")
                .accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid or expired verification token."));
    }

}