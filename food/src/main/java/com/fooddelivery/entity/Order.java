package com.fooddelivery.entity;

import com.fooddelivery.entity.enums.OrderStatus;
import com.fooddelivery.entity.enums.PaymentMethod;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity - Represents customer orders in the system
 * Contains order details, status tracking, payment information
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_order_customer", columnList = "customer_id"),
    @Index(name = "idx_order_restaurant", columnList = "restaurant_id"),
    @Index(name = "idx_order_status", columnList = "order_status"),
    @Index(name = "idx_order_date", columnList = "order_date"),
    @Index(name = "idx_order_number", columnList = "order_number"),
    @Index(name = "idx_order_payment_status", columnList = "payment_status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = false, exclude = {"customer", "restaurant", "deliveryAddress", "orderItems", "statusHistory"})
@ToString(exclude = {"customer", "restaurant", "deliveryAddress", "orderItems", "statusHistory"})
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "Order number is required")
    @Column(name = "order_number", nullable = false, unique = true, length = 20)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_customer"))
    @JsonIgnore
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_restaurant"))
    @JsonIgnore
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_address_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_delivery_address"))
    @JsonIgnore
    private UserAddress deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 30)
    @Builder.Default
    private OrderStatus orderStatus = OrderStatus.PLACED;

    @NotNull(message = "Items total is required")
    @DecimalMin(value = "0.0", message = "Items total must be non-negative")
    @Column(name = "items_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal itemsTotal;

    @DecimalMin(value = "0.0", message = "Delivery charges must be non-negative")
    @Column(name = "delivery_charges", precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal deliveryCharges = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Tax amount must be non-negative")
    @Column(name = "tax_amount", precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Discount amount must be non-negative")
    @Column(name = "discount_amount", precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.0", message = "Total amount must be non-negative")
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 20)
    private PaymentMethod paymentMethod;

    @Column(name = "payment_status", length = 20)
    @Builder.Default
    private String paymentStatus = "PENDING";

    @Column(name = "payment_transaction_id", length = 100)
    private String paymentTransactionId;

    @Column(name = "coupon_code", length = 20)
    private String couponCode;

    @Size(max = 500, message = "Delivery instructions must not exceed 500 characters")
    @Column(name = "delivery_instructions", length = 500)
    private String deliveryInstructions;

    @Column(name = "estimated_delivery_time")
    private LocalDateTime estimatedDeliveryTime;

    @Column(name = "actual_delivery_time")
    private LocalDateTime actualDeliveryTime;

    @Size(max = 500, message = "Cancellation reason must not exceed 500 characters")
    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @Column(name = "cancelled_by")
    private String cancelledBy;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delivery_agent_id", foreignKey = @ForeignKey(name = "fk_order_delivery_agent"))
    @JsonIgnore
    private DeliveryAgent deliveryAgent;

    @Column(name = "delivery_agent_assigned_at")
    private LocalDateTime deliveryAgentAssignedAt;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    @Min(value = 10, message = "Preparation time must be at least 10 minutes")
    @Max(value = 120, message = "Preparation time must not exceed 120 minutes")
    @Column(name = "preparation_time")
    @Builder.Default
    private Integer preparationTime = 30;

    @DecimalMin(value = "0.0", message = "Platform commission must be non-negative")
    @Column(name = "platform_commission", precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal platformCommission = BigDecimal.ZERO;

    @Column(name = "special_instructions", length = 1000)
    private String specialInstructions;

    @Column(name = "is_contactless_delivery", nullable = false)
    @Builder.Default
    private Boolean isContactlessDelivery = false;

    @Column(name = "otp_for_delivery", length = 6)
    private String otpForDelivery;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @Builder.Default
    private List<OrderStatusHistory> statusHistory = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private RatingReview review;

    // Business Methods

    /**
     * Generate unique order number
     */
    @PrePersist
    protected void generateOrderNumber() {
        if (orderNumber == null) {
            // Generate order number: ORD + timestamp + random 3 digits
            String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
            int random = (int) (Math.random() * 999) + 100;
            this.orderNumber = "ORD" + timestamp + random;
        }
        
        if (orderDate == null) {
            this.orderDate = LocalDateTime.now();
        }
        
        if (createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Check if order can be cancelled
     * @return true if order can be cancelled
     */
    public boolean isCancellable() {
        return orderStatus.isCancellableByCustomer() || orderStatus.isCancellableByRestaurant();
    }

    /**
     * Check if order can be cancelled by customer
     * @return true if customer can cancel this order
     */
    public boolean isCancellableByCustomer() {
        return orderStatus.isCancellableByCustomer();
    }

    /**
     * Check if order can be cancelled by restaurant
     * @return true if restaurant can cancel this order
     */
    public boolean isCancellableByRestaurant() {
        return orderStatus.isCancellableByRestaurant();
    }

    /**
     * Check if order is in active status
     * @return true if order is being processed
     */
    public boolean isActive() {
        return orderStatus.isActive();
    }

    /**
     * Check if order is completed
     * @return true if order is delivered
     */
    public boolean isCompleted() {
        return orderStatus == OrderStatus.DELIVERED;
    }

    /**
     * Check if order is cancelled
     * @return true if order is cancelled or rejected
     */
    public boolean isCancelled() {
        return orderStatus == OrderStatus.CANCELLED || orderStatus == OrderStatus.REJECTED;
    }

    /**
     * Check if payment is completed
     * @return true if payment is successful
     */
    public boolean isPaymentCompleted() {
        return "COMPLETED".equalsIgnoreCase(paymentStatus) || 
               "SUCCESS".equalsIgnoreCase(paymentStatus);
    }

    /**
     * Check if order requires payment
     * @return true if payment method is not COD
     */
    public boolean requiresPayment() {
        return paymentMethod != PaymentMethod.COD;
    }

    /**
     * Update order status with history tracking
     * @param newStatus New status to update to
     * @param updatedBy Who updated the status
     * @param notes Optional notes for the status update
     */
    public void updateStatus(OrderStatus newStatus, String updatedBy, String notes) {
        if (orderStatus.canTransitionTo(newStatus)) {
            OrderStatus previousStatus = this.orderStatus;
            this.orderStatus = newStatus;
            
            // Create status history entry
            OrderStatusHistory history = OrderStatusHistory.builder()
                    .order(this)
                    .status(newStatus)
                    .updatedBy(updatedBy)
                    .comments(notes)
                    .createdAt(LocalDateTime.now())
                    .build();
            
            statusHistory.add(history);
            
            // Update timestamps based on status
            switch (newStatus) {
                case DELIVERED:
                    this.actualDeliveryTime = LocalDateTime.now();
                    break;
                case CANCELLED:
                case REJECTED:
                    this.cancelledAt = LocalDateTime.now();
                    this.cancelledBy = updatedBy;
                    break;
                case OUT_FOR_DELIVERY:
                    if (estimatedDeliveryTime == null) {
                        this.estimatedDeliveryTime = LocalDateTime.now().plusMinutes(20);
                    }
                    break;
            }
        } else {
            throw new IllegalStateException("Cannot transition from " + orderStatus + " to " + newStatus);
        }
    }

    /**
     * Calculate total amount based on items, charges, and discounts
     */
    public void calculateTotal() {
        BigDecimal total = itemsTotal;
        
        if (deliveryCharges != null) {
            total = total.add(deliveryCharges);
        }
        
        if (taxAmount != null) {
            total = total.add(taxAmount);
        }
        
        if (discountAmount != null) {
            total = total.subtract(discountAmount);
        }
        
        this.totalAmount = total.max(BigDecimal.ZERO); // Ensure non-negative
    }

    /**
     * Get order items count
     * @return Total number of items in order
     */
    public int getItemsCount() {
        return orderItems.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    /**
     * Get estimated remaining time for delivery
     * @return Minutes remaining for delivery
     */
    public long getEstimatedRemainingMinutes() {
        if (estimatedDeliveryTime == null) {
            return 0;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (estimatedDeliveryTime.isBefore(now)) {
            return 0;
        }
        
        return java.time.Duration.between(now, estimatedDeliveryTime).toMinutes();
    }

    /**
     * Check if order is delayed
     * @return true if order is past estimated delivery time
     */
    public boolean isDelayed() {
        return estimatedDeliveryTime != null && 
               LocalDateTime.now().isAfter(estimatedDeliveryTime) && 
               !isCompleted() && !isCancelled();
    }

    /**
     * Get formatted order summary
     * @return Order summary string
     */
    public String getOrderSummary() {
        return String.format("Order #%s - %s - ₹%.2f - %s", 
                orderNumber, 
                restaurant.getRestaurantName(), 
                totalAmount, 
                orderStatus.getDisplayName());
    }
}