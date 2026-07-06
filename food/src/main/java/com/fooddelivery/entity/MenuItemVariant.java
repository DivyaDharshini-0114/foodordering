package com.fooddelivery.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MenuItemVariant entity for size/variant options (e.g., Small, Medium, Large)
 */
@Entity
@Table(name = "menu_item_variants", indexes = {
    @Index(name = "idx_menu_item_variants_menu_item_id", columnList = "menu_item_id"),
    @Index(name = "idx_menu_item_variants_available", columnList = "menu_item_id, is_available")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemVariant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    @NotNull
    private MenuItem menuItem;
    
    @NotBlank
    @Size(max = 50)
    @Column(name = "name", nullable = false, length = 50)
    private String name; // e.g., "Small", "Medium", "Large", "Regular", "Spicy"
    
    @Size(max = 200)
    @Column(name = "description", length = 200)
    private String description;
    
    @NotNull
    @Column(name = "additional_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal additionalPrice; // Price difference from base item (can be negative)
    
    @Column(name = "display_order")
    private Integer displayOrder;
    
    @Builder.Default
    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * Calculate final price for this variant
     */
    @Transient
    public BigDecimal getFinalPrice() {
        return menuItem.getPrice().add(additionalPrice);
    }
    
    /**
     * Get display name with price info if additional price exists
     */
    @Transient
    public String getDisplayName() {
        if (additionalPrice.compareTo(BigDecimal.ZERO) == 0) {
            return name;
        } else if (additionalPrice.compareTo(BigDecimal.ZERO) > 0) {
            return name + " (+$" + additionalPrice + ")";
        } else {
            return name + " (-$" + additionalPrice.abs() + ")";
        }
    }
}