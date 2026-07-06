package com.fooddelivery.controller;

import com.fooddelivery.dto.AvailabilityUpdateRequest;
import com.fooddelivery.dto.MenuItemDTO;
import com.fooddelivery.entity.MenuItem;
import com.fooddelivery.service.MenuItemService;
import com.fooddelivery.util.ApiMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    /** Customer-facing menu — available items only */
    @GetMapping("/api/restaurants/{restaurantId}/menu")
    public ResponseEntity<List<MenuItemDTO>> getRestaurantMenu(@PathVariable Long restaurantId) {
        List<MenuItemDTO> menu = menuItemService.getMenuItemsByRestaurant(restaurantId).stream()
                .map(ApiMapper::toMenuItemDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(menu);
    }

    /** Owner dashboard — all items including out-of-stock */
    @GetMapping("/api/restaurants/{restaurantId}/menu/all")
    public ResponseEntity<List<MenuItemDTO>> getAllRestaurantMenu(@PathVariable Long restaurantId) {
        List<MenuItemDTO> menu = menuItemService.getAllMenuItemsByRestaurant(restaurantId).stream()
                .map(ApiMapper::toMenuItemDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(menu);
    }

    @GetMapping("/api/menu-items/{id}")
    public ResponseEntity<MenuItemDTO> getMenuItem(@PathVariable Long id) {
        MenuItem item = menuItemService.getMenuItemById(id);
        return ResponseEntity.ok(ApiMapper.toMenuItemDTO(item));
    }

    @PutMapping("/api/menu-items/{id}/availability")
    public ResponseEntity<MenuItemDTO> updateAvailability(
            @PathVariable Long id,
            @RequestBody AvailabilityUpdateRequest request) {

        MenuItem updated = request.getIsAvailable() != null
                ? menuItemService.setAvailability(id, request.getIsAvailable())
                : menuItemService.toggleAvailability(id);
        return ResponseEntity.ok(ApiMapper.toMenuItemDTO(updated));
    }

    @PatchMapping("/api/menu-items/{id}/toggle-availability")
    public ResponseEntity<MenuItemDTO> toggleAvailability(@PathVariable Long id) {
        MenuItem updated = menuItemService.toggleAvailability(id);
        return ResponseEntity.ok(ApiMapper.toMenuItemDTO(updated));
    }
}
