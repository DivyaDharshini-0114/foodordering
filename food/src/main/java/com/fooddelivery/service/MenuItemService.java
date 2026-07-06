package com.fooddelivery.service;

import com.fooddelivery.entity.MenuItem;
import com.fooddelivery.entity.Restaurant;
import com.fooddelivery.exception.ResourceNotFoundException;
import com.fooddelivery.repository.MenuItemRepository;
import com.fooddelivery.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service class for managing menu items.
 *
 * NOTE: This service was refactored to match the current `MenuItem` entity fields
 * (`itemName`, `isVeg`, `isAvailable`, etc.) and the current `MenuItemRepository`
 * methods.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    /**
     * Get all menu items for a restaurant.
     */
    public List<MenuItem> getMenuItemsByRestaurant(Long restaurantId) {
        log.debug("Fetching menu items for restaurant ID: {}", restaurantId);
        return menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId);
    }

    /**
     * Get menu items for a category.
     */
    public List<MenuItem> getMenuItemsByCategory(Long restaurantId, Long categoryId) {
        // Repository supports categoryId-based lookup; restaurantId is not needed.
        log.debug("Fetching menu items for restaurant ID: {} and category ID: {}", restaurantId, categoryId);
        return menuItemRepository.findByCategoryIdAndIsAvailableTrue(categoryId);
    }

    /**
     * Get menu item by ID.
     */
    public MenuItem getMenuItemById(Long id) {
        log.debug("Fetching menu item by ID: {}", id);
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
    }

    /**
     * Create a new menu item.
     */
    public MenuItem createMenuItem(MenuItem menuItem) {
        if (menuItem.getRestaurant() == null || menuItem.getRestaurant().getId() == null) {
            throw new IllegalArgumentException("menuItem.restaurant.id is required");
        }

        log.info("Creating new menu item: {}", menuItem.getItemName());

        Restaurant restaurant = restaurantRepository.findById(menuItem.getRestaurant().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        menuItem.setRestaurant(restaurant);
        return menuItemRepository.save(menuItem);
    }

    /**
     * Update an existing menu item.
     */
    public MenuItem updateMenuItem(Long id, MenuItem updatedMenuItem) {
        log.info("Updating menu item with ID: {}", id);

        MenuItem existingMenuItem = getMenuItemById(id);

        if (updatedMenuItem.getItemName() != null) {
            existingMenuItem.setItemName(updatedMenuItem.getItemName());
        }
        if (updatedMenuItem.getDescription() != null) {
            existingMenuItem.setDescription(updatedMenuItem.getDescription());
        }
        if (updatedMenuItem.getPrice() != null) {
            existingMenuItem.setPrice(updatedMenuItem.getPrice());
        }
        if (updatedMenuItem.getImageUrl() != null) {
            existingMenuItem.setImageUrl(updatedMenuItem.getImageUrl());
        }

        if (updatedMenuItem.getIsVeg() != null) {
            existingMenuItem.setIsVeg(updatedMenuItem.getIsVeg());
        }
        if (updatedMenuItem.getIsAvailable() != null) {
            existingMenuItem.setIsAvailable(updatedMenuItem.getIsAvailable());
        }

        if (updatedMenuItem.getSpiceLevel() != null) {
            existingMenuItem.setSpiceLevel(updatedMenuItem.getSpiceLevel());
        }
        if (updatedMenuItem.getCalories() != null) {
            existingMenuItem.setCalories(updatedMenuItem.getCalories());
        }
        if (updatedMenuItem.getPreparationTime() != null) {
            existingMenuItem.setPreparationTime(updatedMenuItem.getPreparationTime());
        }

        if (updatedMenuItem.getCategory() != null) {
            existingMenuItem.setCategory(updatedMenuItem.getCategory());
        }

        return menuItemRepository.save(existingMenuItem);
    }

    /**
     * Soft delete a menu item (sets availability off).
     */
    public void deleteMenuItem(Long id) {
        log.info("Deleting menu item with ID: {}", id);

        MenuItem menuItem = getMenuItemById(id);
        menuItem.setIsAvailable(false);
        menuItemRepository.save(menuItem);
    }

    /**
     * Search menu items by name within their restaurant.
     */
    public List<MenuItem> searchMenuItems(String searchTerm, Long restaurantId) {
        log.debug("Searching menu items in restaurant ID: {} with term: {}", restaurantId, searchTerm);
        return menuItemRepository.searchByNameInRestaurant(searchTerm, restaurantId);
    }

    /**
     * Search menu items by bestseller.
     */
    public List<MenuItem> getBestsellers(Long restaurantId) {
        log.debug("Fetching bestsellers for restaurant ID: {}", restaurantId);
        return menuItemRepository.findBestsellersByRestaurant(restaurantId);
    }

    /**
     * Get vegetarian/non-vegetarian items.
     */
    public List<MenuItem> getVegTypeMenuItems(Long restaurantId, boolean isVeg) {
        log.debug("Fetching menu items for restaurant ID: {} with isVeg={}", restaurantId, isVeg);
        return menuItemRepository.findByVegTypeInRestaurant(isVeg, restaurantId);
    }

    /**
     * Get all menu items for a restaurant (including unavailable — for owner dashboard).
     */
    @Transactional(readOnly = true)
    public List<MenuItem> getAllMenuItemsByRestaurant(Long restaurantId) {
        log.debug("Fetching all menu items for restaurant ID: {}", restaurantId);
        return menuItemRepository.findByRestaurantId(restaurantId);
    }

    /**
     * Set menu item availability explicitly.
     */
    public MenuItem setAvailability(Long id, boolean isAvailable) {
        log.info("Setting availability for menu item ID: {} to {}", id, isAvailable);
        MenuItem menuItem = getMenuItemById(id);
        menuItem.setIsAvailable(isAvailable);
        return menuItemRepository.save(menuItem);
    }

    /**
     * Toggle menu item availability.
     */
    public MenuItem toggleAvailability(Long id) {
        log.info("Toggling availability for menu item ID: {}", id);

        MenuItem menuItem = getMenuItemById(id);
        menuItem.setIsAvailable(!menuItem.getIsAvailable());
        return menuItemRepository.save(menuItem);
    }

    /**
     * Pagination for active menu items in a restaurant.
     */
    public Page<MenuItem> getMenuItems(Long restaurantId, Pageable pageable) {
        log.debug("Fetching menu items for restaurant ID: {} with pagination", restaurantId);
        return menuItemRepository.findByRestaurantId(restaurantId, pageable);
    }

    /**
     * Price-range query is not currently supported by the repository.
     * Provide a safe no-op wrapper that returns empty list.
     */
    public List<MenuItem> getMenuItemsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.warn("getMenuItemsByPriceRange is not supported by MenuItemRepository in this codebase.");
        return List.of();
    }

    /**
     * Popular menu items query is not currently supported by the repository.
     * Provide a safe no-op wrapper that returns empty list.
     */
    public List<MenuItem> getPopularMenuItems(Long restaurantId) {
        log.warn("getPopularMenuItems is not supported by MenuItemRepository in this codebase.");
        return List.of();
    }
}

