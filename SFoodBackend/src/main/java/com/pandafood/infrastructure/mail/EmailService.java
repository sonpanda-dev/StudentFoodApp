package com.pandafood.infrastructure.mail;

public interface EmailService {
    void sendSimpleEmail(String to, String subject, String body);
    void sendHtmlEmail(String to, String subject, String htmlContent);
    void sendOtpEmail(String to, String otp);
}
