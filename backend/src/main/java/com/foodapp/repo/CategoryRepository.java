package com.foodapp.repo;

import com.foodapp.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
  @Query("select c from Category c where (:brandId is null or c.brand.id = :brandId)")
  List<Category> findAllByBrandId(Long brandId);
}

