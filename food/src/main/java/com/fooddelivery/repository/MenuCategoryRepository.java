package com.fooddelivery.repository;

import com.fooddelivery.entity.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {
    List<MenuCategory> findByRestaurantId(Long restaurantId);
    Optional<MenuCategory> findByRestaurantIdAndNameIgnoreCase(Long restaurantId, String name);
}
