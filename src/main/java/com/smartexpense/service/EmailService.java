package com.smartexpense.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username:noreply@smartexpense.com}")
    private String fromEmail;
    
    /**
     * Send OTP email
     */
    public void sendOtpEmail(String toEmail, String otp) {
        try {
            if (mailSender != null) {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(toEmail);
                message.setSubject("Smart Expense Planner - Your OTP Code");
                message.setText("Your OTP code is: " + otp + "\n\nThis code will expire in 10 minutes.\n\nIf you didn't request this code, please ignore this email.");
                
                mailSender.send(message);
            } else {
                // For development: log OTP to console
                System.out.println("=================================");
                System.out.println("OTP for " + toEmail + ": " + otp);
                System.out.println("=================================");
            }
        } catch (Exception e) {
            // Log error but don't fail - print to console for development
            System.err.println("Failed to send email: " + e.getMessage());
            System.out.println("=================================");
            System.out.println("OTP for " + toEmail + ": " + otp);
            System.out.println("=================================");
        }
    }
    
    /**
     * Send alert email
     */
    public void sendAlertEmail(String toEmail, String subject, String message) {
        try {
            if (mailSender != null) {
                SimpleMailMessage mailMessage = new SimpleMailMessage();
                mailMessage.setFrom(fromEmail);
                mailMessage.setTo(toEmail);
                mailMessage.setSubject(subject);
                mailMessage.setText(message);
                
                mailSender.send(mailMessage);
            }
        } catch (Exception e) {
            System.err.println("Failed to send alert email: " + e.getMessage());
        }
    }
}
