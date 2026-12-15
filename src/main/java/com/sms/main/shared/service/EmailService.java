package com.sms.main.shared.service;

import com.sms.main.shared.util.Constants;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final Constants constants;

    public EmailService(JavaMailSender mailSender, Constants constants) {
        this.mailSender = mailSender;
        this.constants = constants;
    }

    private void send(String toEmail, String ccEmail, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(constants.getOfficialEmail());
        message.setTo(toEmail);

        if (ccEmail != null && !ccEmail.isEmpty()) {
            message.setCc(ccEmail);
        }

        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    public void sendResetEmail(String toEmail, String token) {
        String link = constants.getDomainName() + "/sca/reset-password.html?token=" + token;
        send(toEmail, null, "Reset Password", "Click this link to reset your password:\n" + link);
    }

    public void sendVerificationEmail(String toEmail, String token) {
        String link = constants.getDomainName() + "/api/auth/verify?token=" + token;
        send(toEmail, null, "Verify Your Account", "Click this link to verify your account:\n" + link);
    }

    public void sendEmail(String toEmail, String ccEmail, String subject, String body) {
        send(toEmail, ccEmail, subject, body);
    }
    
}