package com.fooddelivery.service;

import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.entity.User;
import com.fooddelivery.entity.enums.UserRole;
import com.fooddelivery.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Restaurant management operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RestaurantService {
    
    private final RestaurantRepository restaurantRepository;
    private final UserService userService;
    private final NotificationService notificationService;
    
    /**
     * Register a new restaurant
     */
    public Restaurant registerRestaurant(Restaurant restaurant, Long ownerId) {
        log.info("Registering new restaurant: {}", restaurant.getRestaurantName());
        
        // Validate restaurant owner
        User owner = userService.findById(ownerId)
            .orElseThrow(() -> new RuntimeException("Restaurant owner not found"));
        
        if (!owner.hasRole(UserRole.RESTAURANT)) {
            throw new RuntimeException("User is not authorized to create restaurants");
        }
        
        // Set restaurant owner
        restaurant.setUser(owner);
        
        // Set default values
        restaurant.setIsActive(true);
        restaurant.setIsVerified(false);
        restaurant.setRatingAverage(BigDecimal.ZERO);
        restaurant.setTotalRatings(0);
        
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        
        // Send notification to admin for verification
        notificationService.sendRestaurantRegistrationNotification(savedRestaurant);
        
        log.info("Restaurant registered successfully with ID: {}", savedRestaurant.getId());
        return savedRestaurant;
    }
    
    /**
     * Find restaurant by ID
     */
    @Transactional(readOnly = true)
    public Optional<Restaurant> findById(Long id) {
        return restaurantRepository.findById(id);
    }
    
    /**
     * Find restaurants by owner
     */
    @Transactional(readOnly = true)
    public List<Restaurant> findByOwner(Long ownerId) {
        return restaurantRepository.findByUserId(ownerId);
    }
    
    /**
     * Search restaurants with filters
     */
    @Transactional(readOnly = true)
    public Page<Restaurant> searchRestaurants(String searchTerm, String cuisine, 
                                            BigDecimal minRating, Boolean isActive, 
                                            Pageable pageable) {
        return restaurantRepository.searchRestaurants(searchTerm, cuisine, minRating, isActive, pageable);
    }
    
    /**
     * Get nearby restaurants
     */
    @Transactional(readOnly = true)
    public List<Restaurant> findNearbyRestaurants(Double latitude, Double longitude, 
                                                 Double radiusKm, Pageable pageable) {
        return restaurantRepository.findNearbyRestaurants(latitude, longitude, radiusKm, pageable);
    }
    
    /**
     * Update restaurant profile
     */
    public Restaurant updateRestaurant(Long restaurantId, Restaurant updates, Long ownerId) {
        Restaurant existingRestaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        
        // Verify ownership
        if (!existingRestaurant.getUser().getId().equals(ownerId)) {
            throw new RuntimeException("Not authorized to update this restaurant");
        }
        
        // Update allowed fields
        if (updates.getRestaurantName() != null) {
            existingRestaurant.setRestaurantName(updates.getRestaurantName());
        }
        if (updates.getDescription() != null) {
            existingRestaurant.setDescription(updates.getDescription());
        }
        if (updates.getPhone() != null) {
            existingRestaurant.setPhone(updates.getPhone());
        }
        if (updates.getEmail() != null) {
            existingRestaurant.setEmail(updates.getEmail());
        }
        if (updates.getOpeningTime() != null) {
            existingRestaurant.setOpeningTime(updates.getOpeningTime());
        }
        if (updates.getClosingTime() != null) {
            existingRestaurant.setClosingTime(updates.getClosingTime());
        }
        if (updates.getDeliveryRadius() != null) {
            existingRestaurant.setDeliveryRadius(updates.getDeliveryRadius());
        }
        if (updates.getMinOrderValue() != null) {
            existingRestaurant.setMinOrderValue(updates.getMinOrderValue());
        }
        if (updates.getCostForTwo() != null) {
            existingRestaurant.setCostForTwo(updates.getCostForTwo());
        }
        if (updates.getAvgDeliveryTime() != null) {
            existingRestaurant.setAvgDeliveryTime(updates.getAvgDeliveryTime());
        }
        if (updates.getLogoUrl() != null) {
            existingRestaurant.setLogoUrl(updates.getLogoUrl());
        }
        if (updates.getCoverImageUrl() != null) {
            existingRestaurant.setCoverImageUrl(updates.getCoverImageUrl());
        }
        
        return restaurantRepository.save(existingRestaurant);
    }
    
    /**
     * Verify restaurant (admin only)
     */
    public Restaurant verifyRestaurant(Long restaurantId, boolean verified) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        
        restaurant.setIsVerified(verified);
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        
        // Send notification to restaurant owner
        notificationService.sendRestaurantVerificationNotification(savedRestaurant);
        
        log.info("Restaurant {} verification status updated to: {}", restaurantId, verified);
        return savedRestaurant;
    }
    
    /**
     * Activate/deactivate restaurant
     */
    public Restaurant updateRestaurantStatus(Long restaurantId, boolean active, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        
        // Verify ownership
        if (!restaurant.getUser().getId().equals(ownerId)) {
            throw new RuntimeException("Not authorized to update this restaurant");
        }
        
        restaurant.setIsActive(active);
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        
        log.info("Restaurant {} status updated to: {}", restaurantId, active ? "active" : "inactive");
        return savedRestaurant;
    }
    
    /**
     * Get restaurant statistics
     */
    @Transactional(readOnly = true)
    public RestaurantStats getRestaurantStats() {
        long totalRestaurants = restaurantRepository.count();
        long activeRestaurants = restaurantRepository.countByIsActiveTrue();
        long verifiedRestaurants = restaurantRepository.countByIsVerifiedTrue();
        
        return RestaurantStats.builder()
            .totalRestaurants(totalRestaurants)
            .activeRestaurants(activeRestaurants)
            .verifiedRestaurants(verifiedRestaurants)
            .build();
    }
    
    /**
     * Get popular restaurants
     */
    @Transactional(readOnly = true)
    public List<Restaurant> getPopularRestaurants(Pageable pageable) {
        return restaurantRepository.findTopByRatingDesc(pageable);
    }
    
    /**
     * Inner class for restaurant statistics
     */
    @lombok.Data
    @lombok.Builder
    public static class RestaurantStats {
        private long totalRestaurants;
        private long activeRestaurants;
        private long verifiedRestaurants;
    }
}