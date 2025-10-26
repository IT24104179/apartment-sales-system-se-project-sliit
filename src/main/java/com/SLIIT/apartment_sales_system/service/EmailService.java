package com.SLIIT.apartment_sales_system.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    // Get the sender email from properties
    private final String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
        // In a real application, you'd inject this via @Value
        this.senderEmail = "noreply@apartmentsystem.com"; // Replace with your configured sender email
    }

    /**
     * Sends a simple text email.
     * @param to The recipient email address.
     * @param subject The email subject line.
     * @param text The body of the email.
     */
    public void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            System.out.println("Email sent successfully to: " + to);
        } catch (Exception e) {
            // IMPORTANT: Log the error but DO NOT block the main transaction
            System.err.println("Failed to send email to " + to + ". Error: " + e.getMessage());
            // In production, use Async to ensure email failure doesn't stop the booking/payment process.
        }
    }
}