package com.fooddelivery.service;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.OrderItem;
import com.fooddelivery.entity.User;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.entity.enums.OrderStatus;
import com.fooddelivery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Order management operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final RestaurantService restaurantService;
    private final NotificationService notificationService;
    
    /**
     * Create a new order
     */
    public Order createOrder(Order order, Long customerId) {
        log.info("Creating new order for customer: {}", customerId);
        
        // Validate customer
        User customer = userService.findById(customerId)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        
        // Validate restaurant
        Restaurant restaurant = restaurantService.findById(order.getRestaurant().getId())
            .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        
        if (!restaurant.getIsActive()) {
            throw new RuntimeException("Restaurant is currently closed");
        }
        
        // Set order details
        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderTime(LocalDateTime.now());
        
        // Calculate totals
        calculateOrderTotals(order);
        
        Order savedOrder = orderRepository.save(order);
        
        // Send notifications
        notificationService.sendNewOrderNotification(savedOrder);
        
        log.info("Order created successfully with ID: {}", savedOrder.getId());
        return savedOrder;
    }
    
    /**
     * Find order by ID
     */
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }
    
    /**
     * Get customer orders
     */
    @Transactional(readOnly = true)
    public Page<Order> getCustomerOrders(Long customerId, Pageable pageable) {
        return orderRepository.findByCustomerIdOrderByOrderTimeDesc(customerId, pageable);
    }
    
    /**
     * Get restaurant orders
     */
    @Transactional(readOnly = true)
    public Page<Order> getRestaurantOrders(Long restaurantId, Pageable pageable) {
        return orderRepository.findByRestaurantIdOrderByOrderTimeDesc(restaurantId, pageable);
    }
    
    /**
     * Update order status
     */
    public Order updateOrderStatus(Long orderId, OrderStatus status, String notes) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        OrderStatus previousStatus = order.getStatus();
        order.setStatus(status);
        
        // Set specific timestamps
        LocalDateTime now = LocalDateTime.now();
        switch (status) {
            case CONFIRMED -> order.setConfirmedAt(now);
            case PREPARING -> order.setPreparationStartedAt(now);
            case READY -> order.setReadyAt(now);
            case OUT_FOR_DELIVERY -> order.setDeliveryStartedAt(now);
            case DELIVERED -> order.setDeliveredAt(now);
            case CANCELLED -> order.setCancelledAt(now);
        }
        
        if (notes != null) {
            order.setNotes(notes);
        }
        
        Order savedOrder = orderRepository.save(order);
        
        // Send status update notifications
        notificationService.sendOrderStatusUpdateNotification(savedOrder, previousStatus);
        
        log.info("Order {} status updated from {} to {}", orderId, previousStatus, status);
        return savedOrder;
    }
    
    /**
     * Cancel order
     */
    public Order cancelOrder(Long orderId, Long userId, String reason) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        // Validate cancellation permissions
        if (!order.getCustomer().getId().equals(userId) && 
            !order.getRestaurant().getUser().getId().equals(userId)) {
            throw new RuntimeException("Not authorized to cancel this order");
        }
        
        // Check if order can be cancelled
        if (!canCancelOrder(order)) {
            throw new RuntimeException("Order cannot be cancelled at this stage");
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        order.setCancellationReason(reason);
        
        Order savedOrder = orderRepository.save(order);
        
        // Send cancellation notifications
        notificationService.sendOrderCancellationNotification(savedOrder);
        
        log.info("Order {} cancelled by user {}", orderId, userId);
        return savedOrder;
    }
    
    /**
     * Get orders by status
     */
    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    /**
     * Get order statistics
     */
    @Transactional(readOnly = true)
    public OrderStats getOrderStats() {
        long totalOrders = orderRepository.count();
        long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
        long confirmedOrders = orderRepository.countByStatus(OrderStatus.CONFIRMED);
        long deliveredOrders = orderRepository.countByStatus(OrderStatus.DELIVERED);
        BigDecimal totalRevenue = orderRepository.getTotalRevenue();
        
        return OrderStats.builder()
            .totalOrders(totalOrders)
            .pendingOrders(pendingOrders)
            .confirmedOrders(confirmedOrders)
            .deliveredOrders(deliveredOrders)
            .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
            .build();
    }
    
    private void calculateOrderTotals(Order order) {
        BigDecimal subtotal = order.getItems().stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        order.setSubtotal(subtotal);
        
        // Calculate tax (assuming 5% GST)
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.05));
        order.setTax(tax);
        
        // Add delivery fee
        BigDecimal deliveryFee = order.getRestaurant().getDeliveryFee() != null ? 
            order.getRestaurant().getDeliveryFee() : BigDecimal.valueOf(40);
        order.setDeliveryFee(deliveryFee);
        
        // Calculate total
        BigDecimal total = subtotal.add(tax).add(deliveryFee);
        order.setTotal(total);
    }
    
    private boolean canCancelOrder(Order order) {
        return order.getStatus() == OrderStatus.PENDING || 
               order.getStatus() == OrderStatus.CONFIRMED;
    }
    
    /**
     * Inner class for order statistics
     */
    @lombok.Data
    @lombok.Builder
    public static class OrderStats {
        private long totalOrders;
        private long pendingOrders;
        private long confirmedOrders;
        private long deliveredOrders;
        private BigDecimal totalRevenue;
    }
}