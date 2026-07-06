package com.fooddelivery.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

/**
 * Restaurant Cuisine Entity - Represents cuisine types for restaurants
 */
@Entity
@Table(name = "restaurant_cuisines")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantCuisine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cuisine_name", nullable = false, length = 50)
    private String cuisineName;

    @Column(name = "is_primary")
    @Builder.Default
    private Boolean isPrimary = false;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    @JsonIgnore
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuisine_id", nullable = false)
    private Cuisine cuisine;
}