package com.foodapp.repo;

import com.foodapp.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
  @Query("""
    select distinct r
    from Restaurant r
    join MenuItem m on m.restaurant.id = r.id
    where (:brandId is null or r.brand.id = :brandId)
      and (:categoryId is null or m.category.id = :categoryId)
  """)
  List<Restaurant> findDistinctByBrandIdAndCategoryId(Long brandId, Long categoryId);
}

