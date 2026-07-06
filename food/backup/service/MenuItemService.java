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
 * Service class for managing menu items
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    /**
     * Get all menu items for a restaurant
     */
    public List<MenuItem> getMenuItemsByRestaurant(Long restaurantId) {
        log.debug("Fetching menu items for restaurant ID: {}", restaurantId);
        return menuItemRepository.findByRestaurantIdAndIsActiveTrue(restaurantId);
    }

    /**
     * Get menu items by category
     */
    public List<MenuItem> getMenuItemsByCategory(Long restaurantId, Long categoryId) {
        log.debug("Fetching menu items for restaurant ID: {} and category ID: {}", restaurantId, categoryId);
        return menuItemRepository.findByRestaurantIdAndCategoryIdAndIsActiveTrue(restaurantId, categoryId);
    }

    /**
     * Get menu item by ID
     */
    public MenuItem getMenuItemById(Long id) {
        log.debug("Fetching menu item by ID: {}", id);
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found with id: " + id));
    }

    /**
     * Create a new menu item
     */
    public MenuItem createMenuItem(MenuItem menuItem) {
        log.info("Creating new menu item: {}", menuItem.getName());
        
        // Validate restaurant exists
        Restaurant restaurant = restaurantRepository.findById(menuItem.getRestaurant().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
        
        menuItem.setRestaurant(restaurant);
        return menuItemRepository.save(menuItem);
    }

    /**
     * Update an existing menu item
     */
    public MenuItem updateMenuItem(Long id, MenuItem updatedMenuItem) {
        log.info("Updating menu item with ID: {}", id);
        
        MenuItem existingMenuItem = getMenuItemById(id);
        
        // Update fields
        if (updatedMenuItem.getName() != null) {
            existingMenuItem.setName(updatedMenuItem.getName());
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
        if (updatedMenuItem.getIsVegetarian() != null) {
            existingMenuItem.setIsVegetarian(updatedMenuItem.getIsVegetarian());
        }
        if (updatedMenuItem.getIsVegan() != null) {
            existingMenuItem.setIsVegan(updatedMenuItem.getIsVegan());
        }
        if (updatedMenuItem.getIsGlutenFree() != null) {
            existingMenuItem.setIsGlutenFree(updatedMenuItem.getIsGlutenFree());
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
        if (updatedMenuItem.getIsAvailable() != null) {
            existingMenuItem.setIsAvailable(updatedMenuItem.getIsAvailable());
        }
        if (updatedMenuItem.getCategory() != null) {
            existingMenuItem.setCategory(updatedMenuItem.getCategory());
        }

        return menuItemRepository.save(existingMenuItem);
    }

    /**
     * Delete a menu item (soft delete)
     */
    public void deleteMenuItem(Long id) {
        log.info("Deleting menu item with ID: {}", id);
        
        MenuItem menuItem = getMenuItemById(id);
        menuItem.setIsActive(false);
        menuItemRepository.save(menuItem);
    }

    /**
     * Search menu items by name
     */
    public List<MenuItem> searchMenuItems(String searchTerm) {
        log.debug("Searching menu items with term: {}", searchTerm);
        return menuItemRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(searchTerm);
    }

    /**
     * Search menu items by name and restaurant
     */
    public List<MenuItem> searchMenuItems(Long restaurantId, String searchTerm) {
        log.debug("Searching menu items for restaurant ID: {} with term: {}", restaurantId, searchTerm);
        return menuItemRepository.findByRestaurantIdAndNameContainingIgnoreCaseAndIsActiveTrue(restaurantId, searchTerm);
    }

    /**
     * Get menu items by price range
     */
    public List<MenuItem> getMenuItemsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        log.debug("Fetching menu items with price range: {} - {}", minPrice, maxPrice);
        return menuItemRepository.findByPriceBetweenAndIsActiveTrue(minPrice, maxPrice);
    }

    /**
     * Get vegetarian menu items
     */
    public List<MenuItem> getVegetarianMenuItems(Long restaurantId) {
        log.debug("Fetching vegetarian menu items for restaurant ID: {}", restaurantId);
        return menuItemRepository.findByRestaurantIdAndIsVegetarianTrueAndIsActiveTrue(restaurantId);
    }

    /**
     * Get vegan menu items
     */
    public List<MenuItem> getVeganMenuItems(Long restaurantId) {
        log.debug("Fetching vegan menu items for restaurant ID: {}", restaurantId);
        return menuItemRepository.findByRestaurantIdAndIsVeganTrueAndIsActiveTrue(restaurantId);
    }

    /**
     * Toggle menu item availability
     */
    public MenuItem toggleAvailability(Long id) {
        log.info("Toggling availability for menu item ID: {}", id);
        
        MenuItem menuItem = getMenuItemById(id);
        menuItem.setIsAvailable(!menuItem.getIsAvailable());
        return menuItemRepository.save(menuItem);
    }

    /**
     * Get popular menu items (top 10 by order count)
     */
    public List<MenuItem> getPopularMenuItems(Long restaurantId) {
        log.debug("Fetching popular menu items for restaurant ID: {}", restaurantId);
        return menuItemRepository.findTop10ByRestaurantIdAndIsActiveTrueOrderByOrderCountDesc(restaurantId);
    }

    /**
     * Get menu items with pagination
     */
    public Page<MenuItem> getMenuItems(Long restaurantId, Pageable pageable) {
        log.debug("Fetching menu items for restaurant ID: {} with pagination", restaurantId);
        return menuItemRepository.findByRestaurantIdAndIsActiveTrue(restaurantId, pageable);
    }
}