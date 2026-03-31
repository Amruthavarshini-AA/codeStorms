package com.foodapp.service;

import com.foodapp.entity.*;
import com.foodapp.repo.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CatalogService {
  private final BrandRepository brandRepository;
  private final CategoryRepository categoryRepository;
  private final RestaurantRepository restaurantRepository;
  private final MenuItemRepository menuItemRepository;

  public CatalogService(
      BrandRepository brandRepository,
      CategoryRepository categoryRepository,
      RestaurantRepository restaurantRepository,
      MenuItemRepository menuItemRepository
  ) {
    this.brandRepository = brandRepository;
    this.categoryRepository = categoryRepository;
    this.restaurantRepository = restaurantRepository;
    this.menuItemRepository = menuItemRepository;
  }

  public List<BrandDto> getBrands() {
    return brandRepository.findAll().stream().map(b -> new BrandDto(b.getId(), b.getName())).toList();
  }

  public List<CategoryDto> getCategories(Long brandId) {
    return categoryRepository.findAllByBrandId(brandId).stream()
        .map(c -> new CategoryDto(c.getId(), c.getName(), c.getBrand().getId(), c.getBrand().getName()))
        .toList();
  }

  public List<RestaurantDto> getRestaurants(Long brandId, Long categoryId) {
    return restaurantRepository.findDistinctByBrandIdAndCategoryId(brandId, categoryId).stream()
        .map(r -> new RestaurantDto(r.getId(), r.getName(), r.getBrand().getId(), r.getBrand().getName()))
        .toList();
  }

  public List<MenuItemDto> getMenuItems(Long restaurantId) {
    return menuItemRepository.findByRestaurantId(restaurantId).stream()
        .map(m -> new MenuItemDto(
            m.getId(),
            m.getName(),
            m.getDescription(),
            m.getPrice(),
            m.getStockQuantity(),
            m.getRestaurant().getId(),
            m.getRestaurant().getName(),
            m.getCategory().getId(),
            m.getCategory().getName()
        ))
        .toList();
  }

  public record BrandDto(Long id, String name) {
  }

  public record CategoryDto(Long id, String name, Long brandId, String brandName) {
  }

  public record RestaurantDto(Long id, String name, Long brandId, String brandName) {
  }

  public record MenuItemDto(
      Long id,
      String name,
      String description,
      BigDecimal price,
      int stockQuantity,
      Long restaurantId,
      String restaurantName,
      Long categoryId,
      String categoryName
  ) {
  }
}

