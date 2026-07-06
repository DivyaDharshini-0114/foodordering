package com.fooddelivery.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Restaurant Entity - Represents restaurant partners in the system
 * Contains business information, location data, and operational settings
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
@Entity
@Table(name = "restaurants", indexes = {
    @Index(name = "idx_restaurant_user_id", columnList = "user_id"),
    @Index(name = "idx_restaurant_active", columnList = "is_active"),
    @Index(name = "idx_restaurant_verified", columnList = "is_verified"),
    @Index(name = "idx_restaurant_rating", columnList = "rating_average"),
    @Index(name = "idx_restaurant_location", columnList = "latitude, longitude"),
    @Index(name = "idx_restaurant_city", columnList = "city")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = false, exclude = {"user", "menuCategories", "menuItems", "orders", "reviews", "images", "timings", "cuisines"})
@ToString(exclude = {"user", "menuCategories", "menuItems", "orders", "reviews", "images", "timings", "cuisines"})
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_restaurant_user"))
    @JsonIgnore
    private User user;

    @NotBlank(message = "Restaurant name is required")
    @Size(min = 3, max = 100, message = "Restaurant name must be between 3 and 100 characters")
    @Column(name = "restaurant_name", nullable = false, length = 100)
    private String restaurantName;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Column(name = "description", length = 1000)
    private String description;

    @NotBlank(message = "Address is required")
    @Size(max = 500, message = "Address must not exceed 500 characters")
    @Column(name = "address", nullable = false, length = 500)
    private String address;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must not exceed 100 characters")
    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must not exceed 100 characters")
    @Column(name = "state", nullable = false, length = 100)
    private String state;

    @NotBlank(message = "Pincode is required")
    @Size(max = 10, message = "Pincode must not exceed 10 characters")
    @Column(name = "pincode", nullable = false, length = 10)
    private String pincode;

    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Please provide a valid phone number")
    @Column(name = "phone", length = 15)
    private String phone;

    @Email(message = "Please provide a valid email address")
    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Size(max = 500, message = "Cuisine types must not exceed 500 characters")
    @Column(name = "cuisine_types", length = 500)
    private String cuisineTypes;

    @DecimalMin(value = "0.0", message = "Cost for two must be positive")
    @DecimalMax(value = "10000.0", message = "Cost for two must not exceed 10000")
    @Column(name = "cost_for_two", precision = 8, scale = 2)
    private BigDecimal costForTwo;

    @Column(name = "opening_time")
    private LocalTime openingTime;

    @Column(name = "closing_time")
    private LocalTime closingTime;

    @DecimalMin(value = "1.0", message = "Delivery radius must be at least 1 km")
    @DecimalMax(value = "50.0", message = "Delivery radius must not exceed 50 km")
    @Column(name = "delivery_radius", precision = 4, scale = 2)
    @Builder.Default
    private BigDecimal deliveryRadius = new BigDecimal("10.00");

    @Column(name = "is_pure_veg", nullable = false)
    @Builder.Default
    private Boolean isPureVeg = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "fssai_license", length = 50)
    private String fssaiLicense;

    @Column(name = "gst_number", length = 20)
    private String gstNumber;

    @DecimalMin(value = "0.0", message = "Rating must be non-negative")
    @DecimalMax(value = "5.0", message = "Rating must not exceed 5.0")
    @Column(name = "rating_average", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal ratingAverage = BigDecimal.ZERO;

    @Min(value = 0, message = "Total ratings must be non-negative")
    @Column(name = "total_ratings")
    @Builder.Default
    private Integer totalRatings = 0;

    @Min(value = 0, message = "Total reviews must be non-negative")
    @Column(name = "total_reviews")
    @Builder.Default
    private Integer totalReviews = 0;

    @Column(name = "is_verified", nullable = false)
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "verification_date")
    private LocalDateTime verificationDate;

    @Size(max = 500, message = "Verification notes must not exceed 500 characters")
    @Column(name = "verification_notes", length = 500)
    private String verificationNotes;

    @Min(value = 10, message = "Minimum order value must be at least 10")
    @Max(value = 1000, message = "Minimum order value must not exceed 1000")
    @Column(name = "min_order_value")
    @Builder.Default
    private Integer minOrderValue = 100;

    @DecimalMin(value = "0.0", message = "Commission rate must be non-negative")
    @DecimalMax(value = "30.0", message = "Commission rate must not exceed 30%")
    @Column(name = "commission_rate", precision = 4, scale = 2)
    @Builder.Default
    private BigDecimal commissionRate = new BigDecimal("15.00");

    @Min(value = 15, message = "Average delivery time must be at least 15 minutes")
    @Max(value = 120, message = "Average delivery time must not exceed 120 minutes")
    @Column(name = "avg_delivery_time")
    @Builder.Default
    private Integer avgDeliveryTime = 30;

    @Column(name = "featured_until")
    private LocalDateTime featuredUntil;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<MenuCategory> menuCategories = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<MenuItem> menuItems = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Order> orders = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<RatingReview> reviews = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<RestaurantImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<RestaurantTiming> timings = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<RestaurantCuisine> cuisines = new ArrayList<>();

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<Favorite> favorites = new ArrayList<>();

    // Business Methods

    /**
     * Check if restaurant is currently open
     * @return true if restaurant is currently open
     */
    public boolean isOpen() {
        LocalTime now = LocalTime.now();
        return isActive && openingTime != null && closingTime != null && 
               !now.isBefore(openingTime) && now.isBefore(closingTime);
    }

    /**
     * Check if restaurant delivers to a specific location
     * @param targetLatitude Target latitude
     * @param targetLongitude Target longitude
     * @return true if within delivery radius
     */
    public boolean deliversToLocation(BigDecimal targetLatitude, BigDecimal targetLongitude) {
        if (latitude == null || longitude == null || deliveryRadius == null) {
            return false;
        }

        // Simple distance calculation (Haversine formula would be more accurate)
        double distance = calculateDistance(latitude, longitude, targetLatitude, targetLongitude);
        return distance <= deliveryRadius.doubleValue();
    }

    /**
     * Calculate distance between two points in kilometers
     * @param lat1 Restaurant latitude
     * @param lon1 Restaurant longitude
     * @param lat2 Target latitude
     * @param lon2 Target longitude
     * @return Distance in kilometers
     */
    private double calculateDistance(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        final int R = 6371; // Radius of the earth in km
        
        double latDistance = Math.toRadians(lat2.doubleValue() - lat1.doubleValue());
        double lonDistance = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1.doubleValue())) * Math.cos(Math.toRadians(lat2.doubleValue()))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c; // Distance in km
    }

    /**
     * Update rating average based on new rating
     * @param newRating New rating to include
     */
    public void updateRating(BigDecimal newRating) {
        if (newRating == null) return;
        
        BigDecimal currentTotal = ratingAverage.multiply(new BigDecimal(totalRatings));
        BigDecimal newTotal = currentTotal.add(newRating);
        totalRatings++;
        ratingAverage = newTotal.divide(new BigDecimal(totalRatings), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Check if restaurant is featured
     * @return true if currently featured
     */
    public boolean isFeatured() {
        return featuredUntil != null && featuredUntil.isAfter(LocalDateTime.now());
    }

    /**
     * Get formatted address
     * @return Complete formatted address
     */
    public String getFormattedAddress() {
        return address + ", " + city + ", " + state + " - " + pincode;
    }

    /**
     * Get display name for restaurant
     * @return Restaurant name with verification status
     */
    public String getDisplayName() {
        return restaurantName + (isVerified ? " ✓" : "");
    }

    /**
     * Check if has GPS coordinates
     * @return true if latitude and longitude are set
     */
    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    /**
     * Get cuisine types as array
     * @return Array of cuisine types
     */
    public String[] getCuisineTypesArray() {
        return cuisineTypes != null ? cuisineTypes.split(",") : new String[0];
    }

    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}