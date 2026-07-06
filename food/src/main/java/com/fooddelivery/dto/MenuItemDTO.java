package com.fooddelivery.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItemDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String image;
    private Boolean isAvailable;
    private Boolean isVeg;
    private Boolean isBestseller;
    private BigDecimal rating;
    private Integer totalOrders;
    private Integer preparationTime;
    private String spiceLevel;
    private String category;
    private Long restaurantId;
}
