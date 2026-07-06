package com.fooddelivery.util;

import com.fooddelivery.dto.MenuItemDTO;
import com.fooddelivery.dto.OrderDTO;
import com.fooddelivery.dto.OrderItemDTO;
import com.fooddelivery.entity.MenuItem;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderItem;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.entity.enums.OrderStatus;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class ApiMapper {

    private ApiMapper() {}

    public static Map<String, Object> toRestaurantResponse(Restaurant restaurant) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", restaurant.getId());
        map.put("name", restaurant.getRestaurantName());
        map.put("description", restaurant.getDescription() != null ? restaurant.getDescription() : "");
        map.put("cuisine", restaurant.getCuisineTypes() != null
                ? Arrays.asList(restaurant.getCuisineTypes().split(","))
                : List.of());
        map.put("rating", restaurant.getRatingAverage() != null ? restaurant.getRatingAverage().doubleValue() : 0.0);
        map.put("reviewCount", restaurant.getTotalReviews() != null ? restaurant.getTotalReviews() : 0);
        map.put("deliveryTime", (restaurant.getAvgDeliveryTime() != null ? restaurant.getAvgDeliveryTime() : 30) + " min");
        map.put("deliveryFee", 40);
        map.put("minimumOrder", restaurant.getMinOrderValue() != null ? restaurant.getMinOrderValue() : 100);
        map.put("image", restaurant.getLogoUrl() != null ? restaurant.getLogoUrl() : "");
        map.put("coverImage", restaurant.getCoverImageUrl() != null ? restaurant.getCoverImageUrl() : "");
        map.put("isOpen", restaurant.isOpen());
        map.put("distance", 1.0);
        map.put("location", restaurant.getCity());
        map.put("address", restaurant.getFormattedAddress());
        map.put("phone", restaurant.getPhone());
        map.put("tags", List.of());
        map.put("openingHours", formatHours(restaurant));
        map.put("isVeg", Boolean.TRUE.equals(restaurant.getIsPureVeg()));
        map.put("priceRange", List.of(
                restaurant.getCostForTwo() != null ? restaurant.getCostForTwo().intValue() / 2 : 200,
                restaurant.getCostForTwo() != null ? restaurant.getCostForTwo().intValue() : 800
        ));
        map.put("ownerId", restaurant.getUser() != null ? restaurant.getUser().getId() : null);
        return map;
    }

    public static MenuItemDTO toMenuItemDTO(MenuItem item) {
        return MenuItemDTO.builder()
                .id(item.getId())
                .name(item.getItemName())
                .description(item.getDescription())
                .price(item.getEffectivePrice())
                .image(item.getImageUrl())
                .isAvailable(item.getIsAvailable())
                .isVeg(item.getIsVeg())
                .isBestseller(item.getIsBestseller())
                .rating(item.getRatingAverage())
                .totalOrders(item.getTotalOrders())
                .preparationTime(item.getPreparationTime())
                .spiceLevel(item.getSpiceLevel())
                .category(item.getCategory() != null ? item.getCategory().getName() : "General")
                .restaurantId(item.getRestaurant() != null ? item.getRestaurant().getId() : null)
                .build();
    }

    public static OrderDTO toOrderDTO(Order order) {
        List<OrderItemDTO> items = order.getOrderItems() != null
                ? order.getOrderItems().stream().map(ApiMapper::toOrderItemDTO).collect(Collectors.toList())
                : List.of();

        String address = order.getDeliveryAddress() != null
                ? order.getDeliveryAddress().getFormattedAddress()
                : "";

        return OrderDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getOrderStatus())
                .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
                .customerName(order.getCustomer() != null ? order.getCustomer().getUsername() : "")
                .restaurantId(order.getRestaurant() != null ? order.getRestaurant().getId() : null)
                .restaurantName(order.getRestaurant() != null ? order.getRestaurant().getRestaurantName() : "")
                .subtotal(order.getItemsTotal())
                .tax(order.getTaxAmount())
                .deliveryFee(order.getDeliveryCharges())
                .total(order.getTotalAmount())
                .deliveryAddress(address)
                .customerPhone(order.getCustomer() != null ? order.getCustomer().getPhone() : "")
                .notes(order.getSpecialInstructions())
                .orderTime(order.getOrderDate())
                .estimatedDeliveryTime(order.getEstimatedDeliveryTime())
                .deliveredAt(order.getActualDeliveryTime())
                .items(items)
                .build();
    }

    public static Map<String, Object> toRestaurantOrderResponse(Order order) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", order.getId());
        map.put("orderNumber", order.getOrderNumber());
        map.put("customerId", order.getCustomer() != null ? order.getCustomer().getId() : null);
        map.put("customerName", order.getCustomer() != null ? order.getCustomer().getUsername() : "");
        map.put("customerPhone", order.getCustomer() != null ? order.getCustomer().getPhone() : "");
        map.put("customerEmail", order.getCustomer() != null ? order.getCustomer().getEmail() : "");
        map.put("deliveryAddress", order.getDeliveryAddress() != null ? order.getDeliveryAddress().getFormattedAddress() : "");
        map.put("items", order.getOrderItems() != null
                ? order.getOrderItems().stream().map(ApiMapper::toRestaurantOrderItem).collect(Collectors.toList())
                : List.of());
        map.put("totalAmount", order.getTotalAmount());
        map.put("status", toFrontendStatus(order.getOrderStatus()));
        map.put("orderType", "DELIVERY");
        map.put("paymentStatus", mapPaymentStatus(order.getPaymentStatus()));
        map.put("paymentMethod", order.getPaymentMethod() != null ? order.getPaymentMethod().name() : "COD");
        map.put("orderTime", order.getOrderDate());
        map.put("estimatedDeliveryTime", order.getEstimatedDeliveryTime());
        map.put("actualDeliveryTime", order.getActualDeliveryTime());
        map.put("specialInstructions", order.getSpecialInstructions());
        map.put("restaurantId", order.getRestaurant() != null ? order.getRestaurant().getId() : null);
        return map;
    }

    private static Map<String, Object> toRestaurantOrderItem(OrderItem item) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", item.getId());
        map.put("menuItemId", item.getMenuItem() != null ? item.getMenuItem().getId() : null);
        map.put("name", item.getMenuItem() != null ? item.getMenuItem().getItemName() : "");
        map.put("price", item.getUnitPrice());
        map.put("quantity", item.getQuantity());
        map.put("specialInstructions", item.getSpecialInstructions());
        return map;
    }

    private static OrderItemDTO toOrderItemDTO(OrderItem item) {
        return OrderItemDTO.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItem() != null ? item.getMenuItem().getId() : null)
                .itemName(item.getMenuItem() != null ? item.getMenuItem().getItemName() : "")
                .quantity(item.getQuantity())
                .price(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .specialInstructions(item.getSpecialInstructions())
                .build();
    }

    public static String toFrontendStatus(OrderStatus status) {
        if (status == null) return "PENDING";
        return switch (status) {
            case PLACED -> "PENDING";
            case ACCEPTED -> "CONFIRMED";
            default -> status.name();
        };
    }

    public static OrderStatus fromFrontendStatus(String status) {
        if (status == null) return OrderStatus.PLACED;
        return switch (status.toUpperCase()) {
            case "PENDING" -> OrderStatus.PLACED;
            case "CONFIRMED" -> OrderStatus.ACCEPTED;
            default -> OrderStatus.valueOf(status.toUpperCase());
        };
    }

    private static String mapPaymentStatus(String paymentStatus) {
        if (paymentStatus == null) return "PENDING";
        return switch (paymentStatus.toUpperCase()) {
            case "COMPLETED", "SUCCESS", "PAID" -> "PAID";
            case "FAILED" -> "FAILED";
            default -> "PENDING";
        };
    }

    private static String formatHours(Restaurant restaurant) {
        if (restaurant.getOpeningTime() != null && restaurant.getClosingTime() != null) {
            return restaurant.getOpeningTime() + " - " + restaurant.getClosingTime();
        }
        return "10:00 - 22:00";
    }
}
