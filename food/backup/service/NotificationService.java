package com.fooddelivery.service;

import com.fooddelivery.entity.*;
import com.fooddelivery.entity.enums.OrderStatus;
import com.fooddelivery.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for Notification management
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    /**
     * Send welcome notification to new user
     */
    public void sendWelcomeNotification(User user) {
        Notification notification = Notification.builder()
            .user(user)
            .title("Welcome to FoodDelivery!")
            .message("Welcome to our platform! Start exploring restaurants and placing orders.")
            .type(Notification.NotificationType.WELCOME)
            .isRead(false)
            .build();
        
        notificationRepository.save(notification);
        log.info("Welcome notification sent to user: {}", user.getEmail());
    }
    
    /**
     * Send new order notification
     */
    public void sendNewOrderNotification(Order order) {
        // Notify restaurant owner
        Notification restaurantNotification = Notification.builder()
            .user(order.getRestaurant().getUser())
            .title("New Order Received")
            .message("You have received a new order #" + order.getId())
            .type(Notification.NotificationType.ORDER_PLACED)
            .order(order)
            .isRead(false)
            .build();
        
        notificationRepository.save(restaurantNotification);
        log.info("New order notification sent to restaurant: {}", order.getRestaurant().getRestaurantName());
    }
    
    /**
     * Send order status update notification
     */
    public void sendOrderStatusUpdateNotification(Order order, OrderStatus previousStatus) {
        String message = getStatusUpdateMessage(order.getOrderStatus());
        
        Notification customerNotification = Notification.builder()
            .user(order.getCustomer())
            .title("Order Status Updated")
            .message("Your order #" + order.getId() + " " + message)
            .type(Notification.NotificationType.ORDER_CONFIRMED)
            .order(order)
            .isRead(false)
            .build();
        
        notificationRepository.save(customerNotification);
        log.info("Order status update notification sent for order: {}", order.getId());
    }
    
    /**
     * Send order cancellation notification
     */
    public void sendOrderCancellationNotification(Order order) {
        // Notify customer
        Notification customerNotification = Notification.builder()
            .user(order.getCustomer())
            .title("Order Cancelled")
            .message("Your order #" + order.getId() + " has been cancelled.")
            .type(Notification.NotificationType.ORDER_CANCELLED)
            .order(order)
            .isRead(false)
            .build();
        
        notificationRepository.save(customerNotification);
        
        // Notify restaurant owner
        Notification restaurantNotification = Notification.builder()
            .user(order.getRestaurant().getUser())
            .title("Order Cancelled")
            .message("Order #" + order.getId() + " has been cancelled.")
            .type(Notification.NotificationType.ORDER_CANCELLED)
            .order(order)
            .isRead(false)
            .build();
        
        notificationRepository.save(restaurantNotification);
        log.info("Order cancellation notifications sent for order: {}", order.getId());
    }
    
    /**
     * Send restaurant registration notification to admin
     */
    public void sendRestaurantRegistrationNotification(Restaurant restaurant) {
        // In a real application, you'd get admin users from database
        log.info("Restaurant registration notification should be sent to admin for: {}", restaurant.getRestaurantName());
        // Implementation would involve finding admin users and sending notifications
    }
    
    /**
     * Send restaurant verification notification
     */
    public void sendRestaurantVerificationNotification(Restaurant restaurant) {
        String message = restaurant.getIsVerified() ? 
            "Congratulations! Your restaurant has been verified." :
            "Your restaurant verification has been revoked.";
        
        Notification notification = Notification.builder()
            .user(restaurant.getUser())
            .title("Restaurant Verification Update")
            .message(message)
            .type(Notification.NotificationType.RESTAURANT_UPDATE)
            .restaurant(restaurant)
            .isRead(false)
            .build();
        
        notificationRepository.save(notification);
        log.info("Restaurant verification notification sent to: {}", restaurant.getRestaurantName());
    }
    
    /**
     * Get user notifications with pagination
     */
    @Transactional(readOnly = true)
    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
    
    /**
     * Mark notification as read
     */
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("Not authorized to update this notification");
        }
        
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }
    
    /**
     * Get unread notification count for user
     */
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }
    
    private String getStatusUpdateMessage(OrderStatus status) {
        return switch (status) {
            case CONFIRMED -> "has been confirmed and is being prepared.";
            case PREPARING -> "is being prepared.";
            case READY -> "is ready for pickup/delivery.";
            case OUT_FOR_DELIVERY -> "is out for delivery.";
            case DELIVERED -> "has been delivered successfully.";
            case CANCELLED -> "has been cancelled.";
            default -> "status has been updated.";
        };
    }
}
