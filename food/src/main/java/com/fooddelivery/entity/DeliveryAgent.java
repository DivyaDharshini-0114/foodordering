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
import java.util.List;

/**
 * DeliveryAgent entity for managing delivery personnel
 */
@Entity
@Table(name = "delivery_agents", indexes = {
    @Index(name = "idx_delivery_agents_user_id", columnList = "user_id"),
    @Index(name = "idx_delivery_agents_status", columnList = "status"),
    @Index(name = "idx_delivery_agents_is_available", columnList = "is_available"),
    @Index(name = "idx_delivery_agents_zone", columnList = "delivery_zone")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAgent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull
    private User user;
    
    @NotBlank
    @Size(max = 50)
    @Column(name = "license_number", nullable = false, unique = true, length = 50)
    private String licenseNumber;
    
    @NotBlank
    @Size(max = 50)
    @Column(name = "vehicle_number", nullable = false, length = 50)
    private String vehicleNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false)
    private VehicleType vehicleType;
    
    @Size(max = 100)
    @Column(name = "delivery_zone", length = 100)
    private String deliveryZone; // Area/zone they deliver to
    
    @Builder.Default
    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private AgentStatus status = AgentStatus.ACTIVE;
    
    @Column(name = "current_latitude", precision = 10, scale = 8)
    private BigDecimal currentLatitude;
    
    @Column(name = "current_longitude", precision = 11, scale = 8)
    private BigDecimal currentLongitude;
    
    @Column(name = "last_location_update")
    private LocalDateTime lastLocationUpdate;
    
    // Performance metrics
    @Builder.Default
    @Column(name = "total_deliveries", nullable = false)
    private Integer totalDeliveries = 0;
    
    @Builder.Default
    @Column(name = "successful_deliveries", nullable = false)
    private Integer successfulDeliveries = 0;
    
    @Column(name = "average_rating", precision = 3, scale = 2)
    private BigDecimal averageRating;
    
    @Builder.Default
    @Column(name = "total_earnings", precision = 10, scale = 2)
    private BigDecimal totalEarnings = BigDecimal.ZERO;
    
    @Column(name = "profile_image_url")
    private String profileImageUrl;
    
    @Column(name = "emergency_contact_name")
    private String emergencyContactName;
    
    @Column(name = "emergency_contact_phone")
    private String emergencyContactPhone;
    
    @Column(name = "bank_account_number")
    private String bankAccountNumber;
    
    @Column(name = "bank_ifsc_code")
    private String bankIfscCode;
    
    @Column(name = "hire_date")
    private LocalDateTime hireDate;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // Relationship with orders
    @OneToMany(mappedBy = "deliveryAgent", fetch = FetchType.LAZY)
    private List<Order> assignedOrders;
    
    public enum VehicleType {
        BICYCLE,
        MOTORCYCLE,
        SCOOTER,
        CAR,
        VAN
    }
    
    public enum AgentStatus {
        ACTIVE,
        INACTIVE,
        SUSPENDED,
        ON_BREAK,
        OFFLINE
    }
    
    /**
     * Calculate success rate percentage
     */
    @Transient
    public Double getSuccessRate() {
        if (totalDeliveries == 0) return 0.0;
        return (successfulDeliveries.doubleValue() / totalDeliveries.doubleValue()) * 100;
    }
    
    /**
     * Check if agent is currently available for new deliveries
     */
    @Transient
    public Boolean isAvailableForDelivery() {
        return isAvailable && status == AgentStatus.ACTIVE;
    }
    
    /**
     * Update location
     */
    public void updateLocation(BigDecimal latitude, BigDecimal longitude) {
        this.currentLatitude = latitude;
        this.currentLongitude = longitude;
        this.lastLocationUpdate = LocalDateTime.now();
    }
    
    /**
     * Update rating after delivery
     */
    public void updateRating(BigDecimal newRating) {
        if (averageRating == null) {
            averageRating = newRating;
        } else {
            // Simple average calculation - could be improved with weighted average
            averageRating = averageRating.add(newRating).divide(BigDecimal.valueOf(2), 2, BigDecimal.ROUND_HALF_UP);
        }
    }
    
    /**
     * Add earnings from a delivery
     */
    public void addEarnings(BigDecimal amount) {
        if (totalEarnings == null) {
            totalEarnings = amount;
        } else {
            totalEarnings = totalEarnings.add(amount);
        }
    }
}