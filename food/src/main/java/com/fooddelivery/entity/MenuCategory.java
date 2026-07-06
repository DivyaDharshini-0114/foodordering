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

import java.time.LocalDateTime;
import java.util.List;

/**
 * MenuCategory entity for organizing menu items into categories
 */
@Entity
@Table(name = "menu_categories", indexes = {
    @Index(name = "idx_menu_categories_restaurant_id", columnList = "restaurant_id"),
    @Index(name = "idx_menu_categories_restaurant_active", columnList = "restaurant_id, is_active")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuCategory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    @NotNull
    private Restaurant restaurant;
    
    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Size(max = 500)
    @Column(name = "description", length = 500)
    private String description;
    
    @Column(name = "display_order")
    private Integer displayOrder;
    
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // One-to-many relationship with menu items
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<MenuItem> menuItems;
    
    /**
     * Get count of active menu items in this category
     */
    @Transient
    public Long getActiveMenuItemCount() {
        if (menuItems == null) return 0L;
        return menuItems.stream()
            .filter(MenuItem::getIsAvailable)
            .count();
    }
    
    /**
     * Check if category has any active menu items
     */
    @Transient
    public Boolean hasActiveItems() {
        return getActiveMenuItemCount() > 0;
    }
}