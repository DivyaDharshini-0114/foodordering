package com.fooddelivery.entity.enums;

/**
 * User Role Enumeration
 * Defines the different types of users in the food delivery system
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
public enum UserRole {
    /**
     * Customer - Regular users who place food orders
     */
    CUSTOMER("Customer", "Regular user who can place orders and leave reviews"),
    
    /**
     * Restaurant - Restaurant owners/managers who manage their restaurant profile and orders
     */
    RESTAURANT("Restaurant Owner", "Restaurant owner who manages menu, orders, and business operations"),
    
    /**
     * Admin - Platform administrators with full system access
     */
    ADMIN("Administrator", "Platform administrator with full system management access"),
    
    /**
     * Delivery - Delivery partners who deliver orders (Future implementation)
     */
    DELIVERY("Delivery Partner", "Delivery partner who delivers orders to customers");

    private final String displayName;
    private final String description;

    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Get the display name for the role
     * @return Human-readable display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Get the description of the role
     * @return Description of what this role does
     */
    public String getDescription() {
        return description;
    }

    /**
     * Check if this role is a customer role
     * @return true if this is a customer role
     */
    public boolean isCustomer() {
        return this == CUSTOMER;
    }

    /**
     * Check if this role is a restaurant role
     * @return true if this is a restaurant role
     */
    public boolean isRestaurant() {
        return this == RESTAURANT;
    }

    /**
     * Check if this role is an admin role
     * @return true if this is an admin role
     */
    public boolean isAdmin() {
        return this == ADMIN;
    }

    /**
     * Check if this role is a delivery partner role
     * @return true if this is a delivery partner role
     */
    public boolean isDelivery() {
        return this == DELIVERY;
    }

    /**
     * Get role from string (case-insensitive)
     * @param roleString String representation of the role
     * @return UserRole enum or null if not found
     */
    public static UserRole fromString(String roleString) {
        if (roleString == null) {
            return null;
        }
        
        try {
            return UserRole.valueOf(roleString.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Check if a string represents a valid role
     * @param roleString String to check
     * @return true if valid role, false otherwise
     */
    public static boolean isValidRole(String roleString) {
        return fromString(roleString) != null;
    }

    @Override
    public String toString() {
        return displayName;
    }
}