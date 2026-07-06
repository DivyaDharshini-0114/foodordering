package com.fooddelivery.repository;

import com.fooddelivery.entity.RatingReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for RatingReview entity
 */
@Repository
public interface RatingRepository extends JpaRepository<RatingReview, Long> {
    
    List<RatingReview> findByRestaurantId(Long restaurantId);
    
    Page<RatingReview> findByRestaurantId(Long restaurantId, Pageable pageable);
    
    List<RatingReview> findByUserId(Long userId);
    
    Optional<RatingReview> findByUserIdAndOrderId(Long userId, Long orderId);
    
    @Query("SELECT AVG(r.rating) FROM RatingReview r WHERE r.restaurant.id = :restaurantId")
    Double getAverageRatingForRestaurant(@Param("restaurantId") Long restaurantId);
    
    @Query("SELECT COUNT(r) FROM RatingReview r WHERE r.restaurant.id = :restaurantId")
    Long getTotalReviewsForRestaurant(@Param("restaurantId") Long restaurantId);
}