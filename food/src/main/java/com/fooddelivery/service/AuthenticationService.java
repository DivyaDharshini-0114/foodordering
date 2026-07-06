package com.fooddelivery.service;

import com.fooddelivery.entity.User;
import com.fooddelivery.entity.enums.UserRole;
import com.fooddelivery.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for Authentication operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationService {
    
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    
    /**
     * Register a new user
     */
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());
        
        // Check if user already exists
        if (userService.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        
        String username = request.getUsername();
        if (username == null || username.isBlank()) {
            String firstName = request.getFirstName() != null ? request.getFirstName().trim() : "";
            String lastName = request.getLastName() != null ? request.getLastName().trim() : "";
            if (!firstName.isBlank() || !lastName.isBlank()) {
                username = (firstName + " " + lastName).trim();
            } else {
                username = request.getEmail().split("@")[0];
            }
        }
        
        // Create new user
        User user = User.builder()
            .username(username)
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .phone(request.getPhone())
            .role(request.getRole() != null ? request.getRole() : UserRole.CUSTOMER)
            .isActive(true)
            .isVerified(false)
            .emailVerificationToken(UUID.randomUUID().toString())
            .build();
        
        User savedUser = userService.save(user);
        
        // Send verification email
        try {
            emailService.sendEmailVerification(savedUser);
        } catch (Exception e) {
            log.warn("Failed to send verification email: {}", e.getMessage());
        }
        
        // Generate JWT token
        String token = jwtUtil.generateToken(savedUser.getEmail());
        
        log.info("User registered successfully with ID: {}", savedUser.getId());
        
        return AuthResponse.builder()
            .success(true)
            .token(token)
            .user(convertToUserResponse(savedUser))
            .message("Registration successful. Please check your email for verification.")
            .build();
    }
    
    /**
     * Authenticate user login
     */
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());
        
        try {
            // Find user
            User user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
            
            // Check if account is locked
            if (user.isAccountLocked()) {
                throw new RuntimeException("Account is temporarily locked due to multiple failed login attempts");
            }
            
            // Authenticate
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            
            if (authentication.isAuthenticated()) {
                // Reset login attempts and update last login
                user.resetLoginAttempts();
                userService.save(user);
                
                // Generate JWT token
                String token = jwtUtil.generateToken(user.getEmail());
                
                log.info("User logged in successfully: {}", user.getEmail());
                
                return AuthResponse.builder()
                    .success(true)
                    .token(token)
                    .user(convertToUserResponse(user))
                    .message("Login successful")
                    .build();
            } else {
                // Increment failed login attempts
                user.incrementLoginAttempts();
                userService.save(user);
                throw new RuntimeException("Invalid credentials");
            }
            
        } catch (AuthenticationException e) {
            // Increment failed login attempts
            userService.findByEmail(request.getEmail()).ifPresent(user -> {
                user.incrementLoginAttempts();
                userService.save(user);
            });
            
            log.warn("Failed login attempt for email: {}", request.getEmail());
            throw new RuntimeException("Invalid credentials");
        }
    }
    
    /**
     * Verify email address
     */
    public void verifyEmail(String token) {
        User user = userService.findByEmailVerificationToken(token)
            .orElseThrow(() -> new RuntimeException("Invalid verification token"));
        
        user.setIsVerified(true);
        user.setEmailVerificationToken(null);
        userService.save(user);
        
        log.info("Email verified for user: {}", user.getEmail());
    }
    
    /**
     * Request password reset
     */
    public void requestPasswordReset(String email) {
        User user = userService.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        String resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken);
        user.setPasswordResetTokenExpiry(LocalDateTime.now().plusHours(1));
        
        userService.save(user);
        
        // Send password reset email
        try {
            emailService.sendPasswordResetEmail(user, resetToken);
        } catch (Exception e) {
            log.error("Failed to send password reset email: {}", e.getMessage());
            throw new RuntimeException("Failed to send password reset email");
        }
        
        log.info("Password reset requested for email: {}", email);
    }
    
    /**
     * Reset password using token
     */
    public void resetPassword(String token, String newPassword) {
        User user = userService.findByPasswordResetToken(token)
            .orElseThrow(() -> new RuntimeException("Invalid reset token"));
        
        if (!user.isPasswordResetTokenValid()) {
            throw new RuntimeException("Reset token has expired");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        
        userService.save(user);
        
        log.info("Password reset successfully for user: {}", user.getEmail());
    }
    
    /**
     * Change password for authenticated user
     */
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        userService.changePassword(userId, currentPassword, newPassword);
    }
    
    private UserResponse convertToUserResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .phone(user.getPhone())
            .role(user.getRole())
            .isActive(user.getIsActive())
            .isVerified(user.getIsVerified())
            .profileImage(user.getProfileImage())
            .createdAt(user.getCreatedAt())
            .build();
    }
    
    // Request/Response DTOs
    @lombok.Data
    @lombok.Builder
    public static class RegisterRequest {
        private String username;
        private String firstName;
        private String lastName;
        private String email;
        private String password;
        private String phone;
        private UserRole role;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class LoginRequest {
        private String email;
        private String password;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class AuthResponse {
        private boolean success;
        private String token;
        private UserResponse user;
        private String message;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class UserResponse {
        private Long id;
        private String username;
        private String email;
        private String phone;
        private UserRole role;
        private Boolean isActive;
        private Boolean isVerified;
        private String profileImage;
        private LocalDateTime createdAt;
    }
}