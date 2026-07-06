package com.fooddelivery.entity.enums;

/**
 * Order Status Enumeration
 * Defines the different states an order can be in during its lifecycle
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
public enum OrderStatus {
    /**
     * Order has been placed by customer but not yet accepted by restaurant
     */
    PLACED("Order Placed", "📋", "Your order has been placed and is waiting for restaurant confirmation"),
    
    /**
     * Restaurant has accepted the order
     */
    ACCEPTED("Order Accepted", "✅", "Restaurant has accepted your order and will start preparing soon"),
    
    /**
     * Restaurant is preparing the food
     */
    PREPARING("Preparing", "👨‍🍳", "Your delicious food is being prepared by the restaurant"),
    
    /**
     * Food is ready for pickup/delivery
     */
    READY("Ready", "🍽️", "Your order is ready and waiting for pickup"),
    
    /**
     * Order is out for delivery
     */
    OUT_FOR_DELIVERY("Out for Delivery", "🚚", "Your order is on its way to you"),
    
    /**
     * Order has been successfully delivered
     */
    DELIVERED("Delivered", "✅", "Your order has been successfully delivered"),
    
    /**
     * Order was cancelled
     */
    CANCELLED("Cancelled", "❌", "This order has been cancelled"),
    
    /**
     * Order was rejected by restaurant
     */
    REJECTED("Rejected", "❌", "Unfortunately, the restaurant couldn't accept your order");

    private final String displayName;
    private final String icon;
    private final String description;

    OrderStatus(String displayName, String icon, String description) {
        this.displayName = displayName;
        this.icon = icon;
        this.description = description;
    }

    /**
     * Get the display name for the order status
     * @return Human-readable display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Get the icon for the order status
     * @return Unicode icon representing the order status
     */
    public String getIcon() {
        return icon;
    }

    /**
     * Get the description of the order status
     * @return Detailed description of what this status means
     */
    public String getDescription() {
        return description;
    }

    /**
     * Get display name with icon
     * @return Display name with icon prefix
     */
    public String getDisplayNameWithIcon() {
        return icon + " " + displayName;
    }

    /**
     * Get order status from string (case-insensitive)
     * @param statusString String representation of the order status
     * @return OrderStatus enum or null if not found
     */
    public static OrderStatus fromString(String statusString) {
        if (statusString == null) {
            return null;
        }
        
        try {
            return OrderStatus.valueOf(statusString.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Check if a string represents a valid order status
     * @param statusString String to check
     * @return true if valid order status, false otherwise
     */
    public static boolean isValidStatus(String statusString) {
        return fromString(statusString) != null;
    }

    /**
     * Check if this is a terminal status (order is completed or cancelled)
     * @return true if order is in a terminal state
     */
    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED || this == REJECTED;
    }

    /**
     * Check if this is an active status (order is in progress)
     * @return true if order is actively being processed
     */
    public boolean isActive() {
        return this == PLACED || this == ACCEPTED || this == PREPARING || 
               this == READY || this == OUT_FOR_DELIVERY;
    }

    /**
     * Check if this status can be cancelled by customer
     * @return true if customer can cancel order in this status
     */
    public boolean isCancellableByCustomer() {
        return this == PLACED || this == ACCEPTED;
    }

    /**
     * Check if this status can be cancelled by restaurant
     * @return true if restaurant can cancel order in this status
     */
    public boolean isCancellableByRestaurant() {
        return this == PLACED || this == ACCEPTED || this == PREPARING;
    }

    /**
     * Get the next possible statuses from current status
     * @return Array of possible next statuses
     */
    public OrderStatus[] getNextPossibleStatuses() {
        return switch (this) {
            case PLACED -> new OrderStatus[]{ACCEPTED, REJECTED, CANCELLED};
            case ACCEPTED -> new OrderStatus[]{PREPARING, CANCELLED};
            case PREPARING -> new OrderStatus[]{READY, CANCELLED};
            case READY -> new OrderStatus[]{OUT_FOR_DELIVERY, CANCELLED};
            case OUT_FOR_DELIVERY -> new OrderStatus[]{DELIVERED};
            default -> new OrderStatus[0];
        };
    }

    /**
     * Check if transition to another status is valid
     * @param targetStatus Target status to transition to
     * @return true if transition is valid
     */
    public boolean canTransitionTo(OrderStatus targetStatus) {
        OrderStatus[] possibleStatuses = getNextPossibleStatuses();
        for (OrderStatus status : possibleStatuses) {
            if (status == targetStatus) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get estimated time for this status (in minutes)
     * @return Estimated duration for this status
     */
    public int getEstimatedDurationMinutes() {
        return switch (this) {
            case PLACED -> 5;
            case ACCEPTED -> 2;
            case PREPARING -> 25;
            case READY -> 5;
            case OUT_FOR_DELIVERY -> 20;
            default -> 0;
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}