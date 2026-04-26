package com.buddybuild.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("==================================================");
            System.err.println("EMAIL SENDING FAILED (SMTP likely not configured)");
            System.err.println("Simulating email to: " + to);
            System.err.println("Subject: " + subject);
            System.err.println("Body:\n" + body);
            System.err.println("==================================================");
        }
    }

    public void sendVerificationCode(String to, String code) {
        String subject = "Verify your BuddyBuild account";
        String body = "<h3>Welcome to BuddyBuild!</h3>" +
                      "<p>Your email verification code is: <strong>" + code + "</strong></p>" +
                      "<p>Please enter this code on the registration page to complete your signup.</p>";
        sendEmail(to, subject, body);
    }

    public void sendPasswordResetLink(String to, String link) {
        String subject = "Reset your BuddyBuild password";
        String body = "<h3>Password Reset Request</h3>" +
                      "<p>We received a request to reset your password. Click the link below to set a new password:</p>" +
                      "<p><a href=\"" + link + "\">Reset Password</a></p>" +
                      "<p>This link will expire in 1 hour.</p>" +
                      "<p>If you did not request this, please ignore this email.</p>";
        sendEmail(to, subject, body);
    }
}
