package com.fooddelivery.service;

import com.fooddelivery.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Email service for sending various notifications
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    
    private final JavaMailSender javaMailSender;
    
    @Value("${app.mail.from:noreply@fooddelivery.com}")
    private String fromEmail;
    
    /**
     * Send email verification to user
     */
    @Async
    public void sendEmailVerification(User user) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Verify Your Email Address");
            
            String htmlContent = buildEmailVerificationContent(user);
            helper.setText(htmlContent, true);
            
            javaMailSender.send(message);
            log.info("Email verification sent successfully to: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("Failed to send email verification to: {}. Error: {}", user.getEmail(), e.getMessage());
            // Don't throw exception to prevent registration failure
        }
    }
    
    /**
     * Send password reset email
     */
    @Async
    public void sendPasswordResetEmail(User user, String resetToken) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Reset Your Password");
            
            String htmlContent = buildPasswordResetContent(user, resetToken);
            helper.setText(htmlContent, true);
            
            javaMailSender.send(message);
            log.info("Password reset email sent successfully to: {}", user.getEmail());
            
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}. Error: {}", user.getEmail(), e.getMessage());
            throw new RuntimeException("Failed to send password reset email", e);
        }
    }
    
    /**
     * Send order confirmation email
     */
    @Async
    public void sendOrderConfirmation(String email, String orderNumber) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setFrom(fromEmail);
            helper.setTo(email);
            helper.setSubject("Order Confirmation - #" + orderNumber);
            
            String htmlContent = buildOrderConfirmationContent(orderNumber);
            helper.setText(htmlContent, true);
            
            javaMailSender.send(message);
            log.info("Order confirmation email sent to: {} for order: {}", email, orderNumber);
            
        } catch (Exception e) {
            log.error("Failed to send order confirmation email. Error: {}", e.getMessage());
        }
    }
    
    private String buildEmailVerificationContent(User user) {
        return """
            <html>
            <body>
                <h2>Welcome to Food Delivery System!</h2>
                <p>Dear %s,</p>
                <p>Thank you for registering with us. Please verify your email address by clicking the link below:</p>
                <p><a href="http://localhost:3000/verify-email?token=%s">Verify Email</a></p>
                <p>If you didn't create this account, please ignore this email.</p>
                <br>
                <p>Best regards,<br>Food Delivery System Team</p>
            </body>
            </html>
            """.formatted(user.getUsername(), user.getEmailVerificationToken());
    }
    
    private String buildPasswordResetContent(User user, String resetToken) {
        return """
            <html>
            <body>
                <h2>Password Reset Request</h2>
                <p>Dear %s,</p>
                <p>You have requested to reset your password. Please click the link below to reset it:</p>
                <p><a href="http://localhost:3000/reset-password?token=%s">Reset Password</a></p>
                <p>This link will expire in 1 hour.</p>
                <p>If you didn't request this, please ignore this email.</p>
                <br>
                <p>Best regards,<br>Food Delivery System Team</p>
            </body>
            </html>
            """.formatted(user.getUsername(), resetToken);
    }
    
    private String buildOrderConfirmationContent(String orderNumber) {
        return """
            <html>
            <body>
                <h2>Order Confirmation</h2>
                <p>Your order #%s has been confirmed!</p>
                <p>We'll send you updates as your order progresses.</p>
                <br>
                <p>Best regards,<br>Food Delivery System Team</p>
            </body>
            </html>
            """.formatted(orderNumber);
    }
}
