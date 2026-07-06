package com.fooddelivery.controller;

import com.fooddelivery.dto.CreateOrderRequest;
import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.enums.OrderStatus;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.service.OrderService;
import com.fooddelivery.util.ApiMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody CreateOrderRequest request) {
        Order order = orderService.createOrderFromRequest(request);
        return ResponseEntity.ok(ApiMapper.toRestaurantOrderResponse(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable Long id) {
        Order order = orderService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        return ResponseEntity.ok(ApiMapper.toRestaurantOrderResponse(order));
    }

    @GetMapping("/restaurant")
    public ResponseEntity<Map<String, Object>> getRestaurantOrders(
            @RequestParam Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String status) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "orderDate"));
        Page<Order> orders = orderService.getRestaurantOrders(restaurantId, pageable);

        List<Map<String, Object>> orderList = orders.getContent().stream()
                .filter(o -> status == null || status.equalsIgnoreCase("all")
                        || ApiMapper.toFrontendStatus(o.getOrderStatus()).equalsIgnoreCase(status))
                .map(ApiMapper::toRestaurantOrderResponse)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("orders", orderList);
        response.put("totalElements", orders.getTotalElements());
        response.put("totalPages", orders.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getUserOrders(
            @RequestParam Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "orderDate"));
        Page<Order> orders = orderService.getCustomerOrders(customerId, pageable);

        List<Map<String, Object>> orderList = orders.getContent().stream()
                .map(ApiMapper::toRestaurantOrderResponse)
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("orders", orderList);
        response.put("totalElements", orders.getTotalElements());
        response.put("totalPages", orders.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String frontendStatus = body.get("status");
        OrderStatus backendStatus = ApiMapper.fromFrontendStatus(frontendStatus);
        Order updated = orderService.updateOrderStatus(id, backendStatus, null);
        return ResponseEntity.ok(ApiMapper.toRestaurantOrderResponse(updated));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {

        String reason = body != null ? body.get("reason") : "Cancelled by user";
        Order order = orderService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        Long userId = order.getCustomer().getId();
        Order cancelled = orderService.cancelOrder(id, userId, reason);
        return ResponseEntity.ok(ApiMapper.toRestaurantOrderResponse(cancelled));
    }

    @GetMapping("/stats")
    public ResponseEntity<OrderService.OrderStats> getOrderStats() {
        return ResponseEntity.ok(orderService.getOrderStats());
    }
}
