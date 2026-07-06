package com.fooddelivery.repository;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Order entity
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    Optional<Order> findByOrderNumber(String orderNumber);
    
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);
    
    Page<Order> findByRestaurantId(Long restaurantId, Pageable pageable);
    
    List<Order> findByOrderStatus(OrderStatus status);
    
    List<Order> findByCustomerIdAndOrderStatus(Long customerId, OrderStatus status);
    
    List<Order> findByRestaurantIdAndOrderStatus(Long restaurantId, OrderStatus status);
    
    long countByOrderStatus(OrderStatus status);
    
    long countByCustomerId(Long customerId);
    
    long countByRestaurantId(Long restaurantId);
    
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    List<Order> findOrdersBetweenDates(@Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderDate >= CURRENT_DATE")
    long countTodaysOrders();
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.orderDate >= CURRENT_DATE AND o.orderStatus = 'DELIVERED'")
    Double getTodaysRevenue();
    
    @Query("SELECT o FROM Order o WHERE o.deliveryAgent.id = :deliveryAgentId")
    Page<Order> findByDeliveryAgentId(@Param("deliveryAgentId") Long deliveryAgentId, Pageable pageable);
    
    @Query("SELECT o FROM Order o WHERE o.orderStatus IN :statuses ORDER BY o.orderDate DESC")
    List<Order> findByOrderStatusIn(@Param("statuses") List<OrderStatus> statuses);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.restaurant.id = :restaurantId AND o.orderDate >= CURRENT_DATE")
    long countTodaysOrdersForRestaurant(@Param("restaurantId") Long restaurantId);
}