package com.fooddelivery.repository;

import com.fooddelivery.entity.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for MenuItem entity
 */
@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    
    List<MenuItem> findByRestaurantId(Long restaurantId);
    
    List<MenuItem> findByRestaurantIdAndIsAvailableTrue(Long restaurantId);
    
    List<MenuItem> findByCategoryId(Long categoryId);
    
    List<MenuItem> findByCategoryIdAndIsAvailableTrue(Long categoryId);
    
    Page<MenuItem> findByRestaurantId(Long restaurantId, Pageable pageable);
    
    @Query("SELECT m FROM MenuItem m WHERE LOWER(m.itemName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "AND m.restaurant.id = :restaurantId AND m.isAvailable = true")
    List<MenuItem> searchByNameInRestaurant(@Param("name") String name, @Param("restaurantId") Long restaurantId);
    
    @Query("SELECT m FROM MenuItem m WHERE m.isBestseller = true AND m.restaurant.id = :restaurantId " +
           "AND m.isAvailable = true")
    List<MenuItem> findBestsellersByRestaurant(@Param("restaurantId") Long restaurantId);
    
    @Query("SELECT m FROM MenuItem m WHERE m.isVeg = :isVeg AND m.restaurant.id = :restaurantId " +
           "AND m.isAvailable = true")
    List<MenuItem> findByVegTypeInRestaurant(@Param("isVeg") Boolean isVeg, @Param("restaurantId") Long restaurantId);
}