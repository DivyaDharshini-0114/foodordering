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
 * MenuItemCustomization entity for add-ons and customizations
 */
@Entity
@Table(name = "menu_item_customizations", indexes = {
    @Index(name = "idx_menu_item_customizations_menu_item_id", columnList = "menu_item_id"),
    @Index(name = "idx_menu_item_customizations_available", columnList = "menu_item_id, is_available"),
    @Index(name = "idx_menu_item_customizations_group", columnList = "customization_group")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemCustomization {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    @NotNull
    private MenuItem menuItem;
    
    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name; // e.g., "Extra Cheese", "No Onions", "Spicy Sauce"
    
    @Size(max = 200)
    @Column(name = "description", length = 200)
    private String description;
    
    @NotNull
    @Column(name = "additional_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal additionalPrice; // Additional cost for this customization
    
    @Size(max = 50)
    @Column(name = "customization_group", length = 50)
    private String customizationGroup; // e.g., "Toppings", "Spice Level", "Size"
    
    @Builder.Default
    @Column(name = "is_required")
    private Boolean isRequired = false; // Whether customer must select this customization
    
    @Builder.Default
    @Column(name = "is_multiple")
    private Boolean isMultiple = true; // Whether multiple selections allowed in group
    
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
     * Get display name with price info if additional price exists
     */
    @Transient
    public String getDisplayName() {
        if (additionalPrice.compareTo(BigDecimal.ZERO) == 0) {
            return name;
        } else {
            return name + " (+$" + additionalPrice + ")";
        }
    }
    
    /**
     * Check if this customization is free
     */
    @Transient
    public Boolean isFree() {
        return additionalPrice.compareTo(BigDecimal.ZERO) == 0;
    }
}