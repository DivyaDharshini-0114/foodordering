package com.fooddelivery.entity;

import com.fooddelivery.entity.enums.AddressType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * UserAddress Entity - Represents user delivery addresses
 * Supports multiple addresses per user with geolocation data
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
@Entity
@Table(name = "user_addresses", indexes = {
    @Index(name = "idx_user_address_user_id", columnList = "user_id"),
    @Index(name = "idx_user_address_type", columnList = "address_type"),
    @Index(name = "idx_user_address_default", columnList = "is_default"),
    @Index(name = "idx_user_address_location", columnList = "latitude, longitude")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = false, exclude = {"user"})
@ToString(exclude = {"user"})
public class UserAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_user_address_user"))
    @JsonIgnore
    private User user;

    @NotBlank(message = "Address line 1 is required")
    @Size(max = 255, message = "Address line 1 must not exceed 255 characters")
    @Column(name = "address_line1", nullable = false)
    private String addressLine1;

    @Size(max = 255, message = "Address line 2 must not exceed 255 characters")
    @Column(name = "address_line2")
    private String addressLine2;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "address_type", nullable = false, length = 20)
    @Builder.Default
    private AddressType addressType = AddressType.HOME;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Size(max = 50, message = "Label must not exceed 50 characters")
    @Column(name = "label", length = 50)
    private String label;

    @Size(max = 500, message = "Landmark must not exceed 500 characters")
    @Column(name = "landmark", length = 500)
    private String landmark;

    @Size(max = 500, message = "Delivery instructions must not exceed 500 characters")
    @Column(name = "delivery_instructions", length = 500)
    private String deliveryInstructions;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Business Methods

    /**
     * Get formatted address string
     * @return Formatted address for display
     */
    public String getFormattedAddress() {
        StringBuilder address = new StringBuilder();
        address.append(addressLine1);
        
        if (addressLine2 != null && !addressLine2.trim().isEmpty()) {
            address.append(", ").append(addressLine2);
        }
        
        if (landmark != null && !landmark.trim().isEmpty()) {
            address.append(", ").append(landmark);
        }
        
        address.append(", ").append(city)
               .append(", ").append(state)
               .append(" - ").append(pincode);
        
        return address.toString();
    }

    /**
     * Get short address for display in lists
     * @return Short formatted address
     */
    public String getShortAddress() {
        StringBuilder address = new StringBuilder();
        
        if (label != null && !label.trim().isEmpty()) {
            address.append(label).append(" - ");
        }
        
        address.append(addressLine1);
        
        if (addressLine2 != null && !addressLine2.trim().isEmpty()) {
            address.append(", ").append(addressLine2);
        }
        
        address.append(", ").append(city);
        
        return address.toString();
    }

    /**
     * Check if this address has GPS coordinates
     * @return true if latitude and longitude are set
     */
    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    /**
     * Get display label for address
     * @return Address label or address type if no label set
     */
    public String getDisplayLabel() {
        return label != null && !label.trim().isEmpty() ? label : addressType.getDisplayName();
    }

    /**
     * Check if address is complete (has all required fields)
     * @return true if address has all required information
     */
    public boolean isComplete() {
        return addressLine1 != null && !addressLine1.trim().isEmpty() &&
               city != null && !city.trim().isEmpty() &&
               state != null && !state.trim().isEmpty() &&
               pincode != null && !pincode.trim().isEmpty();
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