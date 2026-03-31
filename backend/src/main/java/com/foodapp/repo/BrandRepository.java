package com.foodapp.repo;

import com.foodapp.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {
  boolean existsByNameIgnoreCase(String name);
}

