package com.fooddelivery.controller;

import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.service.RestaurantService;
import com.fooddelivery.service.UserService;
import com.fooddelivery.util.ApiMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createRestaurant(@RequestBody RestaurantRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }

        String email = authentication.getName();
        var owner = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

        Restaurant restaurant = new Restaurant();
        restaurant.setRestaurantName(request.getRestaurantName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setCity(request.getCity());
        restaurant.setState(request.getState());
        restaurant.setPincode(request.getPincode());
        restaurant.setPhone(request.getPhone());
        restaurant.setEmail(request.getEmail());
        restaurant.setLogoUrl(request.getLogoUrl());
        restaurant.setCoverImageUrl(request.getCoverImageUrl());
        restaurant.setCuisineTypes(request.getCuisineTypes());
        restaurant.setCostForTwo(request.getCostForTwo());
        restaurant.setDeliveryRadius(request.getDeliveryRadius());
        restaurant.setMinOrderValue(request.getMinOrderValue());
        restaurant.setAvgDeliveryTime(request.getAvgDeliveryTime());
        restaurant.setIsPureVeg(request.getIsPureVeg());
        restaurant.setIsActive(true);
        restaurant.setIsVerified(false);

        if (request.getOpeningTime() != null) {
            restaurant.setOpeningTime(LocalTime.parse(request.getOpeningTime()));
        }
        if (request.getClosingTime() != null) {
            restaurant.setClosingTime(LocalTime.parse(request.getClosingTime()));
        }

        Restaurant created = restaurantService.registerRestaurant(restaurant, owner.getId());
        return ResponseEntity.ok(ApiMapper.toRestaurantResponse(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRestaurant(
            @PathVariable Long id,
            @RequestBody RestaurantRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("message", "Unauthorized"));
        }

        String email = authentication.getName();
        var owner = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

        Restaurant updates = new Restaurant();
        updates.setRestaurantName(request.getRestaurantName());
        updates.setDescription(request.getDescription());
        updates.setAddress(request.getAddress());
        updates.setCity(request.getCity());
        updates.setState(request.getState());
        updates.setPincode(request.getPincode());
        updates.setPhone(request.getPhone());
        updates.setEmail(request.getEmail());
        updates.setLogoUrl(request.getLogoUrl());
        updates.setCoverImageUrl(request.getCoverImageUrl());
        updates.setCuisineTypes(request.getCuisineTypes());
        updates.setCostForTwo(request.getCostForTwo());
        updates.setDeliveryRadius(request.getDeliveryRadius());
        updates.setMinOrderValue(request.getMinOrderValue());
        updates.setAvgDeliveryTime(request.getAvgDeliveryTime());
        updates.setIsPureVeg(request.getIsPureVeg());

        if (request.getOpeningTime() != null) {
            updates.setOpeningTime(LocalTime.parse(request.getOpeningTime()));
        }
        if (request.getClosingTime() != null) {
            updates.setClosingTime(LocalTime.parse(request.getClosingTime()));
        }

        Restaurant updated = restaurantService.updateRestaurant(id, updates, owner.getId());
        return ResponseEntity.ok(ApiMapper.toRestaurantResponse(updated));
    }

    @lombok.Data
    public static class RestaurantRequest {
        private String restaurantName;
        private String description;
        private String address;
        private String city;
        private String state;
        private String pincode;
        private String phone;
        private String email;
        private String logoUrl;
        private String coverImageUrl;
        private String cuisineTypes;
        private java.math.BigDecimal costForTwo;
        private String openingTime;
        private String closingTime;
        private java.math.BigDecimal deliveryRadius;
        private Integer minOrderValue;
        private Integer avgDeliveryTime;
        private Boolean isPureVeg;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getRestaurants(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) Double minRating) {

        var pageable = PageRequest.of(0, 100);
        var page = restaurantService.searchRestaurants(
                search,
                cuisine,
                minRating != null ? BigDecimal.valueOf(minRating) : null,
                true,
                pageable
        );

        List<Map<String, Object>> result = page.getContent().stream()
                .map(ApiMapper::toRestaurantResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRestaurantById(@PathVariable Long id) {
        Restaurant restaurant = restaurantService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found: " + id));
        return ResponseEntity.ok(ApiMapper.toRestaurantResponse(restaurant));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Map<String, Object>>> getRestaurantsByOwner(@PathVariable Long ownerId) {
        List<Map<String, Object>> result = restaurantService.findByOwner(ownerId).stream()
                .map(ApiMapper::toRestaurantResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchRestaurants(@RequestParam("q") String query) {
        var pageable = PageRequest.of(0, 50);
        var page = restaurantService.searchRestaurants(query, null, null, true, pageable);
        List<Map<String, Object>> result = page.getContent().stream()
                .map(ApiMapper::toRestaurantResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<Map<String, Object>>> getNearbyRestaurants(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "10") Double radius) {

        var pageable = PageRequest.of(0, 50);
        List<Map<String, Object>> result = restaurantService
                .findNearbyRestaurants(latitude, longitude, radius, pageable).stream()
                .map(ApiMapper::toRestaurantResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }
}
