package com.fooddelivery.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Rating entity for restaurant and menu item reviews
 */
@Entity
@Table(name = "ratings", indexes = {
    @Index(name = "idx_ratings_user_id", columnList = "user_id"),
    @Index(name = "idx_ratings_restaurant_id", columnList = "restaurant_id"),
    @Index(name = "idx_ratings_menu_item_id", columnList = "menu_item_id"),
    @Index(name = "idx_ratings_order_id", columnList = "order_id"),
    @Index(name = "idx_ratings_restaurant_rating", columnList = "restaurant_id, rating"),
    @Index(name = "idx_ratings_menu_item_rating", columnList = "menu_item_id, rating")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Rating {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant; // Rating for restaurant (optional)
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id")
    private MenuItem menuItem; // Rating for specific menu item (optional)
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order; // Associated order (optional but recommended for verification)
    
    @NotNull
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating cannot be more than 5")
    @Column(name = "rating", nullable = false)
    private Integer rating; // 1-5 stars
    
    @Size(max = 1000)
    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;
    
    // Separate ratings for different aspects
    @Min(value = 1) @Max(value = 5)
    @Column(name = "food_quality_rating")
    private Integer foodQualityRating;
    
    @Min(value = 1) @Max(value = 5)
    @Column(name = "delivery_time_rating")
    private Integer deliveryTimeRating;
    
    @Min(value = 1) @Max(value = 5)
    @Column(name = "packaging_rating")
    private Integer packagingRating;
    
    @Builder.Default
    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = false; // Whether this rating is from a verified purchase
    
    @Builder.Default
    @Column(name = "is_anonymous", nullable = false)
    private Boolean isAnonymous = false; // Whether to show user name publicly
    
    @Column(name = "helpful_count")
    private Integer helpfulCount = 0; // How many users found this review helpful
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * Check if this is a restaurant rating
     */
    @Transient
    public Boolean isRestaurantRating() {
        return restaurant != null && menuItem == null;
    }
    
    /**
     * Check if this is a menu item rating
     */
    @Transient
    public Boolean isMenuItemRating() {
        return menuItem != null;
    }
    
    /**
     * Get average of aspect ratings if available
     */
    @Transient
    public Double getAspectRatingAverage() {
        int count = 0;
        int total = 0;
        
        if (foodQualityRating != null) {
            total += foodQualityRating;
            count++;
        }
        if (deliveryTimeRating != null) {
            total += deliveryTimeRating;
            count++;
        }
        if (packagingRating != null) {
            total += packagingRating;
            count++;
        }
        
        return count > 0 ? (double) total / count : null;
    }
    
    /**
     * Validation to ensure at least restaurant or menu item is specified
     */
    @PrePersist
    @PreUpdate
    protected void validate() {
        if (restaurant == null && menuItem == null) {
            throw new IllegalStateException("Rating must be associated with either a restaurant or menu item");
        }
    }
}