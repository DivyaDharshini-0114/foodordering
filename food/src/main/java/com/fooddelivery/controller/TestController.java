package com.fooddelivery.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple test controller that provides mock data for admin panel
 */
@RestController
@RequestMapping("/api/admin")
public class TestController {

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", 150);
        stats.put("totalRestaurants", 25);
        stats.put("totalOrders", 1200);
        stats.put("activeUsers", 120);
        stats.put("pendingOrders", 45);
        stats.put("completedOrders", 1100);
        stats.put("revenue", 125000.50);
        stats.put("averageOrderValue", 450.75);
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size) {
        List<Map<String, Object>> users = new ArrayList<>();
        
        for (int i = 0; i < 20; i++) {
            Map<String, Object> user = new HashMap<>();
            user.put("id", i + 1);
            user.put("username", "user" + (i + 1));
            user.put("email", "user" + (i + 1) + "@example.com");
            user.put("phone", "+91 98765" + String.format("%05d", i + 1));
            user.put("role", i % 4 == 0 ? "ADMIN" : i % 3 == 0 ? "RESTAURANT" : "CUSTOMER");
            user.put("isActive", i % 10 != 0);
            user.put("isVerified", i % 5 != 0);
            user.put("createdAt", "2024-0" + ((i % 12) + 1) + "-15T10:30:00");
            users.add(user);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("content", users.subList(page * size, Math.min((page + 1) * size, users.size())));
        response.put("totalElements", users.size());
        response.put("totalPages", (users.size() + size - 1) / size);
        response.put("number", page);
        response.put("size", size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/restaurants")
    public ResponseEntity<?> getAllRestaurants(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        List<Map<String, Object>> restaurants = new ArrayList<>();
        
        String[] restaurantNames = {"Pizza Palace", "Burger King", "Sushi World", "Taco Bell", "Italian Corner", 
                                   "Chinese Garden", "Indian Spice", "Thai Express", "Mexican Fiesta", "French Bistro"};
        
        for (int i = 0; i < restaurantNames.length; i++) {
            Map<String, Object> restaurant = new HashMap<>();
            restaurant.put("id", i + 1);
            restaurant.put("name", restaurantNames[i]);
            restaurant.put("description", "Delicious food from " + restaurantNames[i]);
            restaurant.put("address", (100 + i) + " Main Street, City " + (i + 1));
            restaurant.put("phone", "+91 98765" + String.format("%05d", i + 100));
            restaurant.put("email", restaurantNames[i].toLowerCase().replace(" ", "") + "@restaurant.com");
            restaurant.put("rating", 3.5 + (i % 3) * 0.5);
            restaurant.put("totalOrders", 50 + i * 15);
            restaurant.put("isActive", i % 8 != 0);
            restaurant.put("isVerified", i % 6 != 0);
            restaurant.put("createdAt", "2024-0" + ((i % 12) + 1) + "-10T09:00:00");
            restaurants.add(restaurant);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("content", restaurants.subList(page * size, Math.min((page + 1) * size, restaurants.size())));
        response.put("totalElements", restaurants.size());
        response.put("totalPages", (restaurants.size() + size - 1) / size);
        response.put("number", page);
        response.put("size", size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders(@RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        List<Map<String, Object>> orders = new ArrayList<>();
        
        String[] statuses = {"PLACED", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED"};
        
        for (int i = 0; i < 30; i++) {
            Map<String, Object> order = new HashMap<>();
            order.put("id", i + 1);
            order.put("orderNumber", "ORD" + String.format("%06d", i + 1));
            
            Map<String, Object> customer = new HashMap<>();
            customer.put("id", (i % 10) + 1);
            customer.put("username", "customer" + ((i % 10) + 1));
            customer.put("email", "customer" + ((i % 10) + 1) + "@example.com");
            order.put("customer", customer);
            
            Map<String, Object> restaurant = new HashMap<>();
            restaurant.put("id", (i % 5) + 1);
            restaurant.put("name", "Restaurant " + ((i % 5) + 1));
            order.put("restaurant", restaurant);
            
            order.put("status", statuses[i % statuses.length]);
            order.put("totalAmount", 250.0 + (i * 50.5));
            order.put("deliveryAddress", (200 + i) + " Customer Street, City " + ((i % 3) + 1));
            order.put("customerNotes", i % 4 == 0 ? "Please ring the bell" : "");
            order.put("createdAt", "2024-12-" + String.format("%02d", (i % 28) + 1) + "T" + String.format("%02d", (i % 24)) + ":30:00");
            orders.add(order);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("content", orders.subList(page * size, Math.min((page + 1) * size, orders.size())));
        response.put("totalElements", orders.size());
        response.put("totalPages", (orders.size() + size - 1) / size);
        response.put("number", page);
        response.put("size", size);

        return ResponseEntity.ok(response);
    }

    // CRUD operations that return success messages
    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody Map<String, Object> user) {
        user.put("id", System.currentTimeMillis());
        user.put("createdAt", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> user) {
        user.put("id", id);
        user.put("updatedAt", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "User deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/restaurants")
    public ResponseEntity<?> createRestaurant(@RequestBody Map<String, Object> restaurant) {
        restaurant.put("id", System.currentTimeMillis());
        restaurant.put("createdAt", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(restaurant);
    }

    @PutMapping("/restaurants/{id}")
    public ResponseEntity<?> updateRestaurant(@PathVariable Long id, @RequestBody Map<String, Object> restaurant) {
        restaurant.put("id", id);
        restaurant.put("updatedAt", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(restaurant);
    }

    @DeleteMapping("/restaurants/{id}")
    public ResponseEntity<?> deleteRestaurant(@PathVariable Long id) {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Restaurant deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", id);
        response.put("status", status);
        response.put("updatedAt", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", id);
        response.put("isActive", true);
        response.put("message", "User status toggled successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/restaurants/{id}/toggle-verification")
    public ResponseEntity<?> toggleRestaurantVerification(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", id);
        response.put("isVerified", true);
        response.put("message", "Restaurant verification toggled successfully");
        return ResponseEntity.ok(response);
    }
}