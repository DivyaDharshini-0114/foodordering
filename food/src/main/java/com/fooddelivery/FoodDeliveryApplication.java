package com.fooddelivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main Spring Boot Application Class for Food Delivery System
 * 
 * This is a comprehensive food delivery platform similar to Zomato with features including:
 * - Customer ordering and management
 * - Restaurant management and menu handling
 * - Real-time order tracking
 * - Payment processing
 * - Admin panel for platform management
 * - Rating and review system
 * - Notification system
 * 
 * @author Food Delivery Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditAwareImpl")
@EnableCaching
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
public class FoodDeliveryApplication {

    /**
     * Main method to start the Spring Boot application
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(FoodDeliveryApplication.class, args);
        
        // Application startup message
        System.out.println("""
            
            ====================================================
            🍕 FOOD DELIVERY SYSTEM STARTED SUCCESSFULLY! 🍕
            ====================================================
            
            📍 Server: http://localhost:8080
            📖 API Documentation: http://localhost:8080/swagger-ui.html
            ⚡ Health Check: http://localhost:8080/actuator/health
            
            🚀 Ready to serve delicious food orders!
            
            ====================================================
            """);
    }
}