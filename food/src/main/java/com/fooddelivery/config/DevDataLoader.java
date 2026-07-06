package com.fooddelivery.config;

import com.fooddelivery.entity.*;
import com.fooddelivery.entity.enums.AddressType;
import com.fooddelivery.entity.enums.UserRole;
import com.fooddelivery.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Seeds sample data when running with the {@code dev} profile (H2 in-memory).
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DevDataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserAddressRepository userAddressRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (restaurantRepository.count() > 0) {
            log.info("Dev data already seeded, skipping.");
            return;
        }

        log.info("Seeding dev data...");

        User customer = userRepository.save(User.builder()
                .username("John Customer")
                .email("customer@food.com")
                .password(passwordEncoder.encode("password123"))
                .phone("9876543210")
                .role(UserRole.CUSTOMER)
                .isVerified(true)
                .isActive(true)
                .build());

        User owner = userRepository.save(User.builder()
                .username("Spice Garden Owner")
                .email("owner@food.com")
                .password(passwordEncoder.encode("password123"))
                .phone("9876543211")
                .role(UserRole.RESTAURANT)
                .isVerified(true)
                .isActive(true)
                .build());

        userAddressRepository.save(UserAddress.builder()
                .user(customer)
                .addressLine1("123 Food Street")
                .city("Mumbai")
                .state("Maharashtra")
                .pincode("400001")
                .addressType(AddressType.HOME)
                .isDefault(true)
                .isActive(true)
                .build());

        Restaurant restaurant = restaurantRepository.save(Restaurant.builder()
                .user(owner)
                .restaurantName("Spice Garden")
                .description("Authentic North Indian cuisine with traditional recipes.")
                .address("123 Food Street")
                .city("Mumbai")
                .state("Maharashtra")
                .pincode("400001")
                .phone("9876543211")
                .email("spicegarden@food.com")
                .cuisineTypes("Indian,North Indian")
                .costForTwo(new BigDecimal("600"))
                .openingTime(LocalTime.of(10, 0))
                .closingTime(LocalTime.of(22, 0))
                .isActive(true)
                .isVerified(true)
                .isPureVeg(false)
                .ratingAverage(new BigDecimal("4.5"))
                .totalRatings(120)
                .minOrderValue(100)
                .avgDeliveryTime(35)
                .logoUrl("https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=400")
                .coverImageUrl("https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=800")
                .build());

        MenuCategory mains = menuCategoryRepository.save(MenuCategory.builder()
                .restaurant(restaurant)
                .name("Main Course")
                .description("Signature curries and rice dishes")
                .displayOrder(1)
                .isActive(true)
                .build());

        MenuCategory starters = menuCategoryRepository.save(MenuCategory.builder()
                .restaurant(restaurant)
                .name("Starters")
                .description("Appetizers and snacks")
                .displayOrder(2)
                .isActive(true)
                .build());

        MenuCategory desserts = menuCategoryRepository.save(MenuCategory.builder()
                .restaurant(restaurant)
                .name("Desserts")
                .description("Sweet treats")
                .displayOrder(3)
                .isActive(true)
                .build());

        menuItemRepository.save(MenuItem.builder()
                .restaurant(restaurant)
                .category(mains)
                .itemName("Butter Chicken")
                .description("Creamy tomato curry with tender chicken, served with basmati rice")
                .price(new BigDecimal("299"))
                .imageUrl("https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=300")
                .isVeg(false)
                .isBestseller(true)
                .isAvailable(true)
                .preparationTime(20)
                .spiceLevel("Medium")
                .ratingAverage(new BigDecimal("4.6"))
                .totalOrders(120)
                .build());

        menuItemRepository.save(MenuItem.builder()
                .restaurant(restaurant)
                .category(mains)
                .itemName("Vegetable Biryani")
                .description("Fragrant basmati rice with mixed vegetables and aromatic spices")
                .price(new BigDecimal("249"))
                .imageUrl("https://images.unsplash.com/photo-1563379091335-03a21be50788?w=300")
                .isVeg(true)
                .isBestseller(false)
                .isAvailable(true)
                .preparationTime(25)
                .spiceLevel("Mild")
                .ratingAverage(new BigDecimal("4.4"))
                .totalOrders(85)
                .build());

        menuItemRepository.save(MenuItem.builder()
                .restaurant(restaurant)
                .category(starters)
                .itemName("Paneer Tikka")
                .description("Grilled cottage cheese with bell peppers and mint chutney")
                .price(new BigDecimal("199"))
                .imageUrl("https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=300")
                .isVeg(true)
                .isAvailable(true)
                .preparationTime(15)
                .spiceLevel("Medium")
                .ratingAverage(new BigDecimal("4.3"))
                .totalOrders(60)
                .build());

        menuItemRepository.save(MenuItem.builder()
                .restaurant(restaurant)
                .category(desserts)
                .itemName("Gulab Jamun")
                .description("Sweet milk dumplings in sugar syrup")
                .price(new BigDecimal("99"))
                .imageUrl("https://images.unsplash.com/photo-1571115764595-644a1f56a55c?w=300")
                .isVeg(true)
                .isAvailable(false)
                .preparationTime(10)
                .spiceLevel("None")
                .ratingAverage(new BigDecimal("4.7"))
                .totalOrders(40)
                .build());

        log.info("Dev data seeded: customer id={}, owner id={}, restaurant id={}",
                customer.getId(), owner.getId(), restaurant.getId());
    }
}
