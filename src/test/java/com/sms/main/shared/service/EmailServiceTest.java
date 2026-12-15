package com.sms.main.shared.service;

import com.sms.main.shared.util.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EmailServiceTest {

    private JavaMailSender mailSender;
    private Constants constants;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        constants = mock(Constants.class);
        when(constants.getDomainName()).thenReturn("https://stcyracademy.cloud");
        when(constants.getOfficialEmail()).thenReturn("stcyr1972admin@gmail.com");
        emailService = new EmailService(mailSender, constants);
    }

    @Test
    void testSendResetEmail() {
        emailService.sendResetEmail("user@example.com", "reset123");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertThat(message.getTo()).containsExactly("user@example.com");
        assertThat(message.getSubject()).isEqualTo("Reset Password");
        assertThat(message.getText()).contains(constants.getDomainName() + "/sca/reset-password.html?token=reset123");
    }

    @Test
    void testSendVerificationEmail() {
        emailService.sendVerificationEmail("verify@example.com", "verify123");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertThat(message.getTo()).containsExactly("verify@example.com");
        assertThat(message.getSubject()).isEqualTo("Verify Your Account");
        assertThat(message.getText()).contains(constants.getDomainName() + "/api/auth/verify?token=verify123");
    }

    @Test
    void testSendEmailWithCc() {
        emailService.sendEmail("to@example.com", "cc@example.com", "Hello", "This is a test");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();
        assertThat(message.getTo()).containsExactly("to@example.com");
        assertThat(message.getCc()).containsExactly("cc@example.com");
        assertThat(message.getSubject()).isEqualTo("Hello");
        assertThat(message.getText()).isEqualTo("This is a test");
    }

}