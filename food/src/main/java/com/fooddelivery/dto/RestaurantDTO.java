package com.fooddelivery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantDTO {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private String address;
    private String phone;
    private String email;
    private String cuisineTypes;
    private BigDecimal rating;
    private Integer totalRatings;
    private Boolean isActive;
    private Boolean isVerified;
    private String openingHours;
    private Integer deliveryRadius;
    private BigDecimal minOrderAmount;
    private BigDecimal deliveryFee;
    private Integer estimatedDeliveryTime;
    private LocalDateTime createdAt;
}