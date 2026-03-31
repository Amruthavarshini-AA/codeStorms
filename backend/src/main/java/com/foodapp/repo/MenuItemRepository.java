package com.foodapp.repo;

import com.foodapp.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
  @Query("select m from MenuItem m where m.restaurant.id = :restaurantId order by m.name asc")
  List<MenuItem> findByRestaurantId(@Param("restaurantId") Long restaurantId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select m from MenuItem m where m.id = :id")
  MenuItem findByIdForUpdate(@Param("id") Long id);
}

