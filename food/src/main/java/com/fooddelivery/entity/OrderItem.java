package com.fooddelivery.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * OrderItem entity representing individual items in an order
 */
@Entity
@Table(name = "order_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @NotNull
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_item_id", nullable = false)
    @NotNull
    private MenuItem menuItem;
    
    @NotNull
    @Positive
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @NotNull
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @NotNull
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    @Column(name = "special_instructions", columnDefinition = "TEXT")
    private String specialInstructions;
    
    // Many-to-many relationship with customizations
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "order_item_customizations",
        joinColumns = @JoinColumn(name = "order_item_id"),
        inverseJoinColumns = @JoinColumn(name = "customization_id")
    )
    private List<MenuItemCustomization> customizations;
    
    // Selected variant if applicable
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    private MenuItemVariant selectedVariant;
    
    /**
     * Calculate total price based on quantity, unit price, and customizations
     */
    public void calculateTotalPrice() {
        BigDecimal basePrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        
        if (customizations != null && !customizations.isEmpty()) {
            BigDecimal customizationTotal = customizations.stream()
                .map(MenuItemCustomization::getAdditionalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .multiply(BigDecimal.valueOf(quantity));
            basePrice = basePrice.add(customizationTotal);
        }
        
        this.totalPrice = basePrice;
    }
    
    @PrePersist
    @PreUpdate
    protected void onSave() {
        calculateTotalPrice();
    }
}