package com.fooddelivery.dto;

import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    private Long customerId;
    private Long restaurantId;
    private List<OrderLineRequest> items;
    private String paymentMethod;
    private String orderType;
    private DeliveryAddressRequest deliveryAddress;
    private String specialInstructions;

    @Data
    public static class OrderLineRequest {
        private Long menuItemId;
        private Integer quantity;
        private String specialInstructions;
    }

    @Data
    public static class DeliveryAddressRequest {
        private String type;
        private String address;
        private String landmark;
    }
}
