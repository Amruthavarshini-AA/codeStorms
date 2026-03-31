package com.foodapp.bootstrap;

import com.foodapp.entity.*;
import com.foodapp.repo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
  private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

  private final BrandRepository brandRepository;
  private final CategoryRepository categoryRepository;
  private final RestaurantRepository restaurantRepository;
  private final MenuItemRepository menuItemRepository;
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public DataInitializer(
      BrandRepository brandRepository,
      CategoryRepository categoryRepository,
      RestaurantRepository restaurantRepository,
      MenuItemRepository menuItemRepository,
      UserRepository userRepository,
      PasswordEncoder passwordEncoder
  ) {
    this.brandRepository = brandRepository;
    this.categoryRepository = categoryRepository;
    this.restaurantRepository = restaurantRepository;
    this.menuItemRepository = menuItemRepository;
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (brandRepository.count() > 0) {
      log.info("Catalog already seeded. Skipping initialization.");
      return;
    }

    // Brand
    Brand brand = new Brand("HCLTech Pizza Mart");
    brandRepository.save(brand);

    // Categories
    Category pizza = categoryRepository.save(new Category("Pizza", brand));
    Category coldDrinks = categoryRepository.save(new Category("Cold Drinks", brand));
    Category breads = categoryRepository.save(new Category("Breads", brand));

    // Restaurant
    Restaurant restaurant = restaurantRepository.save(new Restaurant("HCLTech Eats - Central", brand));

    // Menu items + stock (inventory)
    menuItemRepository.save(new MenuItem(
        "Margherita Pizza",
        "Classic tomato, mozzarella, and basil.",
        new BigDecimal("199.00"),
        50,
        restaurant,
        pizza
    ));
    menuItemRepository.save(new MenuItem(
        "Pepperoni Pizza",
        "Pepperoni slices with mozzarella.",
        new BigDecimal("249.00"),
        30,
        restaurant,
        pizza
    ));
    menuItemRepository.save(new MenuItem(
        "Veggie Supreme",
        "Loaded with seasonal veggies.",
        new BigDecimal("229.00"),
        40,
        restaurant,
        pizza
    ));

    menuItemRepository.save(new MenuItem(
        "Coke (330ml)",
        "Chilled cola can.",
        new BigDecimal("49.00"),
        120,
        restaurant,
        coldDrinks
    ));
    menuItemRepository.save(new MenuItem(
        "Sprite (330ml)",
        "Chilled lemon-lime soda can.",
        new BigDecimal("49.00"),
        90,
        restaurant,
        coldDrinks
    ));
    menuItemRepository.save(new MenuItem(
        "Mango Iced Tea",
        "Sweet mango iced tea.",
        new BigDecimal("89.00"),
        60,
        restaurant,
        coldDrinks
    ));

    menuItemRepository.save(new MenuItem(
        "Garlic Bread",
        "Buttery garlic bread with herbs.",
        new BigDecimal("99.00"),
        70,
        restaurant,
        breads
    ));
    menuItemRepository.save(new MenuItem(
        "Butter Naan",
        "Soft naan with butter.",
        new BigDecimal("69.00"),
        110,
        restaurant,
        breads
    ));
    menuItemRepository.save(new MenuItem(
        "Cheesy Breadsticks",
        "Crispy breadsticks with cheese.",
        new BigDecimal("129.00"),
        45,
        restaurant,
        breads
    ));

    // Seed a demo user for faster judge testing
    if (!userRepository.existsByEmailIgnoreCase("demo@foodapp.com")) {
      User demo = new User(
          "demo@foodapp.com",
          passwordEncoder.encode("Demo1234!"),
          "ROLE_USER"
      );
      userRepository.save(demo);
    }

    log.info("Catalog seeded with demo data.");
  }
}

