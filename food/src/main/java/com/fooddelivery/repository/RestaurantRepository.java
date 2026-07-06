package com.fooddelivery.repository;

import com.fooddelivery.entity.Restaurant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Restaurant entity
 */
@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    List<Restaurant> findByUserId(Long userId);
    
    Optional<Restaurant> findByUserIdAndId(Long userId, Long restaurantId);
    
    List<Restaurant> findByIsActiveTrue();
    
    List<Restaurant> findByIsActiveFalse();
    
    List<Restaurant> findByIsVerifiedTrue();
    
    List<Restaurant> findByIsVerifiedFalse();
    
    long countByIsActiveTrue();
    
    long countByIsVerifiedTrue();
    
    @Query("SELECT r FROM Restaurant r WHERE " +
           "(:searchTerm IS NULL OR LOWER(r.restaurantName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "(:cuisine IS NULL OR LOWER(r.cuisineTypes) LIKE LOWER(CONCAT('%', :cuisine, '%'))) AND " +
           "(:minRating IS NULL OR r.ratingAverage >= :minRating) AND " +
           "(:isActive IS NULL OR r.isActive = :isActive)")
    Page<Restaurant> searchRestaurants(@Param("searchTerm") String searchTerm,
                                     @Param("cuisine") String cuisine,
                                     @Param("minRating") BigDecimal minRating,
                                     @Param("isActive") Boolean isActive,
                                     Pageable pageable);
    
    @Query("SELECT r FROM Restaurant r WHERE r.isActive = true AND r.isVerified = true " +
           "ORDER BY r.ratingAverage DESC")
    List<Restaurant> findTopByRatingDesc(Pageable pageable);
    
    @Query("SELECT r FROM Restaurant r WHERE r.isActive = true AND r.isVerified = true " +
           "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(r.latitude)) * " +
           "cos(radians(r.longitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
           "sin(radians(r.latitude)))) <= :radiusKm")
    List<Restaurant> findNearbyRestaurants(@Param("latitude") Double latitude,
                                         @Param("longitude") Double longitude,
                                         @Param("radiusKm") Double radiusKm,
                                         Pageable pageable);
    
    @Query("SELECT r FROM Restaurant r WHERE LOWER(r.cuisineTypes) LIKE LOWER(CONCAT('%', :cuisine, '%')) " +
           "AND r.isActive = true AND r.isVerified = true")
    List<Restaurant> findByCuisine(@Param("cuisine") String cuisine);
    
    @Query("SELECT COUNT(r) FROM Restaurant r WHERE r.createdAt >= CURRENT_DATE")
    long countTodaysSignups();
    
    @Query("SELECT r FROM Restaurant r WHERE r.featuredUntil IS NOT NULL AND r.featuredUntil > CURRENT_TIMESTAMP " +
           "AND r.isActive = true AND r.isVerified = true")
    List<Restaurant> findFeaturedRestaurants(Pageable pageable);
    
    List<Restaurant> findByRestaurantNameContainingIgnoreCase(String name);
}