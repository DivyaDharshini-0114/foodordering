package com.fooddelivery.service;

import com.fooddelivery.entity.User;
import com.fooddelivery.entity.enums.UserRole;
import com.fooddelivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for User management operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final NotificationService notificationService;
    
    /**
     * Register a new user
     */
    public User registerUser(User user) {
        log.info("Registering new user with email: {}", user.getEmail());
        
        // Validate user doesn't already exist
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        if (user.getPhone() != null && userRepository.existsByPhone(user.getPhone())) {
            throw new RuntimeException("Phone number already exists");
        }
        
        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Set default values
        if (user.getRole() == null) {
            user.setRole(UserRole.CUSTOMER);
        }
        
        user.setIsActive(true);
        user.setIsVerified(false);
        
        User savedUser = userRepository.save(user);
        
        // Send welcome notification
        notificationService.sendWelcomeNotification(savedUser);
        
        // Send email verification (if email service is configured)
        try {
            emailService.sendEmailVerification(savedUser);
        } catch (Exception e) {
            log.warn("Failed to send email verification to {}: {}", user.getEmail(), e.getMessage());
        }
        
        log.info("User registered successfully with ID: {}", savedUser.getId());
        return savedUser;
    }
    
    /**
     * Find user by email
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    /**
     * Find user by ID
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }
    
    /**
     * Save user
     */
    public User save(User user) {
        return userRepository.save(user);
    }
    
    /**
     * Update user profile
     */
    public User updateProfile(Long userId, User userUpdates) {
        User existingUser = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Update allowed fields
        if (userUpdates.getUsername() != null) {
            existingUser.setUsername(userUpdates.getUsername());
        }
        if (userUpdates.getPhone() != null) {
            // Check if phone number is already taken by another user
            Optional<User> userWithPhone = userRepository.findByPhone(userUpdates.getPhone());
            if (userWithPhone.isPresent() && !userWithPhone.get().getId().equals(userId)) {
                throw new RuntimeException("Phone number already exists");
            }
            existingUser.setPhone(userUpdates.getPhone());
        }
        // Additional profile fields can be added here
        
        return userRepository.save(existingUser);
    }
    
    /**
     * Change user password
     */
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        log.info("Password changed for user ID: {}", userId);
    }
    
    /**
     * Verify user email
     */
    public void verifyEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setIsVerified(true);
        userRepository.save(user);
        
        log.info("Email verified for user: {}", email);
    }
    
    /**
     * Deactivate user account
     */
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setIsActive(false);
        userRepository.save(user);
        
        log.info("User account deactivated: {}", userId);
    }
    
    /**
     * Get users by role with pagination
     */
    @Transactional(readOnly = true)
    public Page<User> getUsersByRole(UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }
    
    /**
     * Search users
     */
    @Transactional(readOnly = true)
    public Page<User> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.searchByNameOrEmail(searchTerm, pageable);
    }
    
    /**
     * Get user statistics
     */
    @Transactional(readOnly = true)
    public UserStats getUserStats() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByIsActiveTrue();
        long customers = userRepository.countByRole(UserRole.CUSTOMER);
        long restaurants = userRepository.countByRole(UserRole.RESTAURANT);
        
        return UserStats.builder()
            .totalUsers(totalUsers)
            .activeUsers(activeUsers)
            .customerCount(customers)
            .restaurantCount(restaurants)
            .build();
    }
    
    /**
     * Find user by email verification token
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmailVerificationToken(String token) {
        return userRepository.findByEmailVerificationToken(token);
    }
    
    /**
     * Find user by password reset token
     */
    @Transactional(readOnly = true)
    public Optional<User> findByPasswordResetToken(String token) {
        return userRepository.findByPasswordResetToken(token);
    }
    
    /**
     * Inner class for user statistics
     */
    @lombok.Data
    @lombok.Builder
    public static class UserStats {
        private long totalUsers;
        private long activeUsers;
        private long customerCount;
        private long restaurantCount;
    }
}
