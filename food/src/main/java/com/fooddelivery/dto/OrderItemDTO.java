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
public class OrderItemDTO {
    private Long id;
    private Long menuItemId;
    private String itemName;
    private String itemDescription;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalPrice;
    private String specialInstructions;
}