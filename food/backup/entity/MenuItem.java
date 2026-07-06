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
import java.util.ArrayList;
import java.util.List;

/**
 * MenuItem Entity - Represents individual menu items of restaurants
 * Contains item details, pricing, availability, and customization options
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
@Entity
@Table(name = "menu_items", indexes = {
    @Index(name = "idx_menu_item_restaurant", columnList = "restaurant_id"),
    @Index(name = "idx_menu_item_category", columnList = "category_id"),
    @Index(name = "idx_menu_item_available", columnList = "is_available"),
    @Index(name = "idx_menu_item_veg", columnList = "is_veg"),
    @Index(name = "idx_menu_item_bestseller", columnList = "is_bestseller"),
    @Index(name = "idx_menu_item_rating", columnList = "rating_average"),
    @Index(name = "idx_menu_item_name", columnList = "item_name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = false, exclude = {"restaurant", "category", "variants", "customizations", "orderItems", "cartItems"})
@ToString(exclude = {"restaurant", "category", "variants", "customizations", "orderItems", "cartItems"})
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_menu_item_restaurant"))
    @JsonIgnore
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false, foreignKey = @ForeignKey(name = "fk_menu_item_category"))
    @JsonIgnore
    private MenuCategory category;

    @NotBlank(message = "Item name is required")
    @Size(min = 2, max = 100, message = "Item name must be between 2 and 100 characters")
    @Column(name = "item_name", nullable = false, length = 100)
    private String itemName;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Column(name = "description", length = 1000)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "1.0", message = "Price must be at least ₹1")
    @DecimalMax(value = "10000.0", message = "Price must not exceed ₹10,000")
    @Column(name = "price", nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "is_veg", nullable = false)
    @Builder.Default
    private Boolean isVeg = true;

    @Column(name = "is_bestseller", nullable = false)
    @Builder.Default
    private Boolean isBestseller = false;

    @Column(name = "is_available", nullable = false)
    @Builder.Default
    private Boolean isAvailable = true;

    @Min(value = 5, message = "Preparation time must be at least 5 minutes")
    @Max(value = 60, message = "Preparation time must not exceed 60 minutes")
    @Column(name = "preparation_time")
    @Builder.Default
    private Integer preparationTime = 15;

    @Size(max = 20, message = "Spice level must not exceed 20 characters")
    @Column(name = "spice_level", length = 20)
    private String spiceLevel;

    @Min(value = 0, message = "Calories must be non-negative")
    @Max(value = 5000, message = "Calories must not exceed 5000")
    @Column(name = "calories")
    private Integer calories;

    @DecimalMin(value = "0.0", message = "Rating must be non-negative")
    @DecimalMax(value = "5.0", message = "Rating must not exceed 5.0")
    @Column(name = "rating_average", precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal ratingAverage = BigDecimal.ZERO;

    @Min(value = 0, message = "Total orders must be non-negative")
    @Column(name = "total_orders")
    @Builder.Default
    private Integer totalOrders = 0;

    @Column(name = "ingredients", length = 1000)
    private String ingredients;

    @Column(name = "allergen_info", length = 500)
    private String allergenInfo;

    @Column(name = "nutritional_info", length = 1000)
    private String nutritionalInfo;

    @DecimalMin(value = "0.0", message = "Discount percentage must be non-negative")
    @DecimalMax(value = "100.0", message = "Discount percentage must not exceed 100")
    @Column(name = "discount_percentage", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    @Column(name = "discount_valid_until")
    private LocalDateTime discountValidUntil;

    @Size(max = 100, message = "Tags must not exceed 100 characters")
    @Column(name = "tags", length = 100)
    private String tags;

    @Column(name = "is_seasonal", nullable = false)
    @Builder.Default
    private Boolean isSeasonal = false;

    @Column(name = "seasonal_start")
    private LocalDateTime seasonalStart;

    @Column(name = "seasonal_end")
    private LocalDateTime seasonalEnd;

    @Min(value = 0, message = "Display order must be non-negative")
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(name = "is_featured", nullable = false)
    @Builder.Default
    private Boolean isFeatured = false;

    @Column(name = "chef_special", nullable = false)
    @Builder.Default
    private Boolean chefSpecial = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "menuItem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<MenuItemVariant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "menuItem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<MenuItemCustomization> customizations = new ArrayList<>();

    @OneToMany(mappedBy = "menuItem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "menuItem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<CartItem> cartItems = new ArrayList<>();

    // Business Methods

    /**
     * Get the effective price after applying discount
     * @return Discounted price
     */
    public BigDecimal getEffectivePrice() {
        if (discountPercentage == null || discountPercentage.compareTo(BigDecimal.ZERO) == 0) {
            return price;
        }
        
        if (discountValidUntil != null && discountValidUntil.isBefore(LocalDateTime.now())) {
            return price;
        }
        
        BigDecimal discount = price.multiply(discountPercentage).divide(new BigDecimal("100"));
        return price.subtract(discount);
    }

    /**
     * Check if item is currently on discount
     * @return true if discount is active
     */
    public boolean isOnDiscount() {
        return discountPercentage != null && 
               discountPercentage.compareTo(BigDecimal.ZERO) > 0 &&
               (discountValidUntil == null || discountValidUntil.isAfter(LocalDateTime.now()));
    }

    /**
     * Check if item is available for ordering
     * @return true if item can be ordered
     */
    public boolean canBeOrdered() {
        boolean basicAvailability = isAvailable && restaurant.getIsActive();
        
        if (!basicAvailability) {
            return false;
        }
        
        // Check seasonal availability
        if (isSeasonal) {
            LocalDateTime now = LocalDateTime.now();
            if (seasonalStart != null && now.isBefore(seasonalStart)) {
                return false;
            }
            if (seasonalEnd != null && now.isAfter(seasonalEnd)) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * Get formatted price display
     * @return Formatted price string
     */
    public String getFormattedPrice() {
        BigDecimal effectivePrice = getEffectivePrice();
        if (isOnDiscount()) {
            return String.format("₹%.2f (₹%.2f)", effectivePrice, price);
        }
        return String.format("₹%.2f", effectivePrice);
    }

    /**
     * Get veg/non-veg indicator
     * @return Veg or non-veg indicator
     */
    public String getVegIndicator() {
        return isVeg ? "🟢 VEG" : "🔴 NON-VEG";
    }

    /**
     * Get spice level indicator
     * @return Spice level with emoji
     */
    public String getSpiceLevelIndicator() {
        if (spiceLevel == null) {
            return "";
        }
        
        return switch (spiceLevel.toLowerCase()) {
            case "mild" -> "🌶️ Mild";
            case "medium" -> "🌶️🌶️ Medium";
            case "hot" -> "🌶️🌶️🌶️ Hot";
            case "very hot" -> "🌶️🌶️🌶️🌶️ Very Hot";
            default -> spiceLevel;
        };
    }

    /**
     * Check if item has customization options
     * @return true if customizations are available
     */
    public boolean hasCustomizations() {
        return customizations != null && !customizations.isEmpty();
    }

    /**
     * Check if item has size variants
     * @return true if variants are available
     */
    public boolean hasVariants() {
        return variants != null && !variants.isEmpty();
    }

    /**
     * Get tags as array
     * @return Array of tags
     */
    public String[] getTagsArray() {
        return tags != null ? tags.split(",") : new String[0];
    }

    /**
     * Add tag to item
     * @param tag Tag to add
     */
    public void addTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) {
            return;
        }
        
        if (tags == null || tags.isEmpty()) {
            tags = tag.trim();
        } else if (!tags.contains(tag.trim())) {
            tags += "," + tag.trim();
        }
    }

    /**
     * Remove tag from item
     * @param tag Tag to remove
     */
    public void removeTag(String tag) {
        if (tags == null || tag == null) {
            return;
        }
        
        String[] tagArray = tags.split(",");
        List<String> tagList = new ArrayList<>();
        
        for (String t : tagArray) {
            if (!t.trim().equals(tag.trim())) {
                tagList.add(t.trim());
            }
        }
        
        tags = String.join(",", tagList);
    }

    /**
     * Update rating average (called when new orders are placed)
     * @param newRating New rating to include
     */
    public void updateRating(BigDecimal newRating) {
        if (newRating == null) return;
        
        // This is a simplified version - in real implementation, 
        // ratings would be tracked separately
        BigDecimal currentTotal = ratingAverage.multiply(new BigDecimal(totalOrders));
        BigDecimal newTotal = currentTotal.add(newRating);
        totalOrders++;
        ratingAverage = newTotal.divide(new BigDecimal(totalOrders), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Get popularity score based on orders and rating
     * @return Popularity score
     */
    public double getPopularityScore() {
        double orderScore = Math.log(totalOrders + 1) * 10; // Log scale for orders
        double ratingScore = ratingAverage.doubleValue() * 20; // Rating contribution
        return orderScore + ratingScore;
    }

    /**
     * Check if item is popular (high order count)
     * @return true if item has high order count
     */
    public boolean isPopular() {
        return totalOrders >= 50; // Configurable threshold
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