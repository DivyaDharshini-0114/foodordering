package com.fooddelivery.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Restaurant Timing Entity - Represents operating hours for restaurants
 */
@Entity
@Table(name = "restaurant_timings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantTiming {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(name = "opening_time")
    private LocalTime openingTime;

    @Column(name = "closing_time")
    private LocalTime closingTime;

    @Column(name = "is_closed")
    @Builder.Default
    private Boolean isClosed = false;

    @Column(name = "break_start_time")
    private LocalTime breakStartTime;

    @Column(name = "break_end_time")
    private LocalTime breakEndTime;

    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    @JsonIgnore
    private Restaurant restaurant;

    /**
     * Check if restaurant is open at current time
     */
    public boolean isOpenNow() {
        if (isClosed) return false;
        
        LocalTime now = LocalTime.now();
        return now.isAfter(openingTime) && now.isBefore(closingTime) &&
               (breakStartTime == null || breakEndTime == null || 
                now.isBefore(breakStartTime) || now.isAfter(breakEndTime));
    }
}