package com.fooddelivery.service;

import com.fooddelivery.dto.CreateOrderRequest;
import com.fooddelivery.entity.*;
import com.fooddelivery.entity.enums.AddressType;
import com.fooddelivery.entity.enums.OrderStatus;
import com.fooddelivery.entity.enums.PaymentMethod;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.repository.MenuItemRepository;
import com.fooddelivery.repository.OrderRepository;
import com.fooddelivery.repository.UserAddressRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private static final BigDecimal DELIVERY_CHARGE = new BigDecimal("40.00");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserAddressRepository userAddressRepository;
    private final UserService userService;
    private final RestaurantService restaurantService;
    private final NotificationService notificationService;

    public Order createOrderFromRequest(CreateOrderRequest request) {
        if (request.getCustomerId() == null) {
            throw new IllegalArgumentException("customerId is required");
        }
        if (request.getRestaurantId() == null) {
            throw new IllegalArgumentException("restaurantId is required");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        User customer = userService.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Restaurant restaurant = restaurantService.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getIsActive()) {
            throw new IllegalStateException("Restaurant is currently closed");
        }

        UserAddress deliveryAddress = resolveDeliveryAddress(customer, request);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal itemsTotal = BigDecimal.ZERO;

        for (CreateOrderRequest.OrderLineRequest line : request.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(line.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + line.getMenuItemId()));

            if (!menuItem.getRestaurant().getId().equals(restaurant.getId())) {
                throw new IllegalArgumentException("Menu item " + line.getMenuItemId() + " does not belong to this restaurant");
            }
            if (!menuItem.canBeOrdered()) {
                throw new IllegalStateException("Menu item '" + menuItem.getItemName() + "' is out of stock");
            }

            int qty = line.getQuantity() != null && line.getQuantity() > 0 ? line.getQuantity() : 1;
            BigDecimal unitPrice = menuItem.getEffectivePrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));

            OrderItem orderItem = OrderItem.builder()
                    .menuItem(menuItem)
                    .quantity(qty)
                    .unitPrice(unitPrice)
                    .totalPrice(lineTotal)
                    .specialInstructions(line.getSpecialInstructions())
                    .build();

            orderItems.add(orderItem);
            itemsTotal = itemsTotal.add(lineTotal);
        }

        BigDecimal taxAmount = itemsTotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal deliveryCharges = DELIVERY_CHARGE;

        PaymentMethod paymentMethod = parsePaymentMethod(request.getPaymentMethod());

        Order order = Order.builder()
                .customer(customer)
                .restaurant(restaurant)
                .deliveryAddress(deliveryAddress)
                .orderItems(orderItems)
                .itemsTotal(itemsTotal)
                .deliveryCharges(deliveryCharges)
                .taxAmount(taxAmount)
                .discountAmount(BigDecimal.ZERO)
                .paymentMethod(paymentMethod)
                .paymentStatus(paymentMethod == PaymentMethod.COD ? "PENDING" : "PENDING")
                .specialInstructions(request.getSpecialInstructions())
                .orderStatus(OrderStatus.PLACED)
                .orderDate(LocalDateTime.now())
                .build();

        orderItems.forEach(item -> item.setOrder(order));
        order.calculateTotal();

        Order savedOrder = orderRepository.save(order);
        notificationService.sendNewOrderNotification(savedOrder);
        log.info("Order created with ID: {} for restaurant: {}", savedOrder.getId(), restaurant.getId());
        return savedOrder;
    }

    private UserAddress resolveDeliveryAddress(User customer, CreateOrderRequest request) {
        return userAddressRepository.findFirstByUserIdAndIsDefaultTrue(customer.getId())
                .orElseGet(() -> {
                    CreateOrderRequest.DeliveryAddressRequest addr = request.getDeliveryAddress();
                    String line1 = addr != null && addr.getAddress() != null ? addr.getAddress() : "Default Address";
                    UserAddress newAddress = UserAddress.builder()
                            .user(customer)
                            .addressLine1(line1)
                            .city("Mumbai")
                            .state("Maharashtra")
                            .pincode("400001")
                            .landmark(addr != null ? addr.getLandmark() : null)
                            .addressType(AddressType.HOME)
                            .isDefault(true)
                            .isActive(true)
                            .build();
                    return userAddressRepository.save(newAddress);
                });
    }

    private PaymentMethod parsePaymentMethod(String method) {
        if (method == null || method.isBlank()) {
            return PaymentMethod.COD;
        }
        return switch (method.toUpperCase()) {
            case "CARD", "CREDIT_CARD" -> PaymentMethod.CREDIT_CARD;
            case "DEBIT_CARD" -> PaymentMethod.DEBIT_CARD;
            case "UPI" -> PaymentMethod.UPI;
            case "WALLET" -> PaymentMethod.WALLET;
            case "CASH", "COD" -> PaymentMethod.COD;
            default -> PaymentMethod.fromString(method) != null ? PaymentMethod.fromString(method) : PaymentMethod.COD;
        };
    }

    public Order createOrder(Order order, Long customerId) {
        log.info("Creating new order for customer: {}", customerId);

        User customer = userService.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Restaurant restaurant = restaurantService.findById(order.getRestaurant().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (!restaurant.getIsActive()) {
            throw new IllegalStateException("Restaurant is currently closed");
        }

        order.setCustomer(customer);
        order.setRestaurant(restaurant);
        order.setOrderStatus(OrderStatus.PLACED);
        order.setOrderDate(LocalDateTime.now());
        order.calculateTotal();

        Order savedOrder = orderRepository.save(order);
        notificationService.sendNewOrderNotification(savedOrder);
        log.info("Order created successfully with ID: {}", savedOrder.getId());
        return savedOrder;
    }

    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Page<Order> getCustomerOrders(Long customerId, Pageable pageable) {
        return orderRepository.findByCustomerId(customerId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Order> getRestaurantOrders(Long restaurantId, Pageable pageable) {
        return orderRepository.findByRestaurantId(restaurantId, pageable);
    }

    public Order updateOrderStatus(Long orderId, OrderStatus status, String notes) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        OrderStatus previousStatus = order.getOrderStatus();
        String updatedBy = order.getCustomer() != null ? String.valueOf(order.getCustomer().getId()) : "system";

        order.updateStatus(status, updatedBy, notes);

        Order savedOrder = orderRepository.save(order);
        notificationService.sendOrderStatusUpdateNotification(savedOrder, previousStatus);

        log.info("Order {} status updated from {} to {}", orderId, previousStatus, status);
        return savedOrder;
    }

    public Order cancelOrder(Long orderId, Long userId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (!order.getCustomer().getId().equals(userId)
                && !order.getRestaurant().getUser().getId().equals(userId)) {
            throw new IllegalStateException("Not authorized to cancel this order");
        }

        if (!order.isCancellable()) {
            throw new IllegalStateException("Order cannot be cancelled at this stage");
        }

        order.updateStatus(OrderStatus.CANCELLED, String.valueOf(userId), reason);

        Order savedOrder = orderRepository.save(order);
        notificationService.sendOrderCancellationNotification(savedOrder);

        log.info("Order {} cancelled by user {}", orderId, userId);
        return savedOrder;
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByOrderStatus(status);
    }

    @Transactional(readOnly = true)
    public OrderStats getOrderStats() {
        long totalOrders = orderRepository.count();
        long placedOrders = orderRepository.countByOrderStatus(OrderStatus.PLACED);
        long acceptedOrders = orderRepository.countByOrderStatus(OrderStatus.ACCEPTED);
        long deliveredOrders = orderRepository.countByOrderStatus(OrderStatus.DELIVERED);
        Double totalRevenue = orderRepository.getTodaysRevenue();

        return OrderStats.builder()
                .totalOrders(totalOrders)
                .pendingOrders(placedOrders)
                .confirmedOrders(acceptedOrders)
                .deliveredOrders(deliveredOrders)
                .totalRevenue(totalRevenue != null ? BigDecimal.valueOf(totalRevenue) : BigDecimal.ZERO)
                .build();
    }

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
