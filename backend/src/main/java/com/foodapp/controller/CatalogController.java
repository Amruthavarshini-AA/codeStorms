package com.foodapp.controller;

import com.foodapp.service.CatalogService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/catalog", produces = MediaType.APPLICATION_JSON_VALUE)
public class CatalogController {
  private final CatalogService catalogService;

  public CatalogController(CatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @GetMapping("/brands")
  public List<CatalogService.BrandDto> brands() {
    return catalogService.getBrands();
  }

  @GetMapping("/categories")
  public List<CatalogService.CategoryDto> categories(@RequestParam("brandId") Long brandId) {
    return catalogService.getCategories(brandId);
  }

  @GetMapping("/restaurants")
  public List<CatalogService.RestaurantDto> restaurants(
      @RequestParam("brandId") Long brandId,
      @RequestParam("categoryId") Long categoryId
  ) {
    return catalogService.getRestaurants(brandId, categoryId);
  }

  @GetMapping("/menu")
  public List<CatalogService.MenuItemDto> menu(@RequestParam("restaurantId") Long restaurantId) {
    return catalogService.getMenuItems(restaurantId);
  }
}

