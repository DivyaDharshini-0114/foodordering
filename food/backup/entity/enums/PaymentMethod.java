package com.fooddelivery.entity.enums;

/**
 * Payment Method Enumeration
 * Defines the different payment methods available in the system
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
public enum PaymentMethod {
    /**
     * Credit Card payment
     */
    CREDIT_CARD("Credit Card", "💳", true, "Secure credit card payment"),
    
    /**
     * Debit Card payment
     */
    DEBIT_CARD("Debit Card", "💳", true, "Secure debit card payment"),
    
    /**
     * UPI (Unified Payments Interface) payment
     */
    UPI("UPI", "📱", true, "Instant UPI payment"),
    
    /**
     * Net Banking payment
     */
    NET_BANKING("Net Banking", "🏦", true, "Internet banking payment"),
    
    /**
     * Digital Wallet payment (PayTM, PhonePe, Google Pay, etc.)
     */
    WALLET("Digital Wallet", "📱", true, "Digital wallet payment"),
    
    /**
     * Cash on Delivery
     */
    COD("Cash on Delivery", "💵", false, "Pay with cash upon delivery"),
    
    /**
     * Platform Wallet (internal wallet system)
     */
    PLATFORM_WALLET("Platform Wallet", "💰", true, "Pay using your platform wallet balance");

    private final String displayName;
    private final String icon;
    private final boolean requiresOnlinePayment;
    private final String description;

    PaymentMethod(String displayName, String icon, boolean requiresOnlinePayment, String description) {
        this.displayName = displayName;
        this.icon = icon;
        this.requiresOnlinePayment = requiresOnlinePayment;
        this.description = description;
    }

    /**
     * Get the display name for the payment method
     * @return Human-readable display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Get the icon for the payment method
     * @return Unicode icon representing the payment method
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
     * Check if this payment method requires online payment
     * @return true if online payment is required
     */
    public boolean requiresOnlinePayment() {
        return requiresOnlinePayment;
    }

    /**
     * Get the description of the payment method
     * @return Description of the payment method
     */
    public String getDescription() {
        return description;
    }

    /**
     * Get payment method from string (case-insensitive)
     * @param methodString String representation of the payment method
     * @return PaymentMethod enum or null if not found
     */
    public static PaymentMethod fromString(String methodString) {
        if (methodString == null) {
            return null;
        }
        
        try {
            return PaymentMethod.valueOf(methodString.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Check if a string represents a valid payment method
     * @param methodString String to check
     * @return true if valid payment method, false otherwise
     */
    public static boolean isValidMethod(String methodString) {
        return fromString(methodString) != null;
    }

    /**
     * Check if this is a card payment method
     * @return true if this is a card payment
     */
    public boolean isCardPayment() {
        return this == CREDIT_CARD || this == DEBIT_CARD;
    }

    /**
     * Check if this is a digital payment method
     * @return true if this is a digital payment
     */
    public boolean isDigitalPayment() {
        return this == UPI || this == WALLET || this == PLATFORM_WALLET;
    }

    /**
     * Check if this is cash on delivery
     * @return true if this is COD
     */
    public boolean isCashOnDelivery() {
        return this == COD;
    }

    /**
     * Check if this is a wallet payment
     * @return true if this is any type of wallet payment
     */
    public boolean isWalletPayment() {
        return this == WALLET || this == PLATFORM_WALLET;
    }

    /**
     * Get all online payment methods
     * @return Array of online payment methods
     */
    public static PaymentMethod[] getOnlinePaymentMethods() {
        return new PaymentMethod[]{
            CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, WALLET, PLATFORM_WALLET
        };
    }

    /**
     * Get all offline payment methods
     * @return Array of offline payment methods
     */
    public static PaymentMethod[] getOfflinePaymentMethods() {
        return new PaymentMethod[]{COD};
    }

    /**
     * Get payment methods suitable for small amounts (under ₹100)
     * @return Array of payment methods good for small amounts
     */
    public static PaymentMethod[] getSmallAmountMethods() {
        return new PaymentMethod[]{UPI, WALLET, PLATFORM_WALLET, COD};
    }

    /**
     * Get payment methods suitable for large amounts (over ₹1000)
     * @return Array of payment methods good for large amounts
     */
    public static PaymentMethod[] getLargeAmountMethods() {
        return new PaymentMethod[]{CREDIT_CARD, DEBIT_CARD, NET_BANKING, UPI};
    }

    /**
     * Check if payment method is instant
     * @return true if payment is processed instantly
     */
    public boolean isInstantPayment() {
        return this == UPI || this == WALLET || this == PLATFORM_WALLET;
    }

    /**
     * Get processing time for this payment method in minutes
     * @return Estimated processing time in minutes
     */
    public int getProcessingTimeMinutes() {
        return switch (this) {
            case UPI, WALLET, PLATFORM_WALLET -> 1;
            case CREDIT_CARD, DEBIT_CARD -> 2;
            case NET_BANKING -> 5;
            case COD -> 0; // No processing time as it's cash
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}