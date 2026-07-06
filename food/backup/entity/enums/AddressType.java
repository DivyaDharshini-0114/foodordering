package com.fooddelivery.entity.enums;

/**
 * Address Type Enumeration
 * Defines the different types of addresses a user can have
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
public enum AddressType {
    /**
     * Home address - User's residential address
     */
    HOME("Home", "🏠"),
    
    /**
     * Work address - User's office or workplace address
     */
    WORK("Work", "🏢"),
    
    /**
     * Other address - Any other custom address
     */
    OTHER("Other", "📍");

    private final String displayName;
    private final String icon;

    AddressType(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    /**
     * Get the display name for the address type
     * @return Human-readable display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Get the icon for the address type
     * @return Unicode icon representing the address type
     */
    public String getIcon() {
        return icon;
    }

    /**
     * Get display name with icon
     * @return Display name with icon prefix
     */
    public String getDisplayNameWithIcon() {
        return icon + " " + displayName;
    }

    /**
     * Get address type from string (case-insensitive)
     * @param typeString String representation of the address type
     * @return AddressType enum or null if not found
     */
    public static AddressType fromString(String typeString) {
        if (typeString == null) {
            return null;
        }
        
        try {
            return AddressType.valueOf(typeString.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Check if a string represents a valid address type
     * @param typeString String to check
     * @return true if valid address type, false otherwise
     */
    public static boolean isValidType(String typeString) {
        return fromString(typeString) != null;
    }

    /**
     * Check if this is a home address type
     * @return true if this is a home address
     */
    public boolean isHome() {
        return this == HOME;
    }

    /**
     * Check if this is a work address type
     * @return true if this is a work address
     */
    public boolean isWork() {
        return this == WORK;
    }

    /**
     * Check if this is an other address type
     * @return true if this is an other address
     */
    public boolean isOther() {
        return this == OTHER;
    }

    @Override
    public String toString() {
        return displayName;
    }
}