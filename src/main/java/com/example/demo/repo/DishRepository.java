package com.example.demo.repo;

import com.example.demo.model.Dish;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DishRepository extends JpaRepository<Dish, Long> {
    List<Dish> findByActiveTrueAndArchivedFalseOrderByNameAsc();
    List<Dish> findByArchivedFalseOrderByNameAsc();
    List<Dish> findAllByOrderByNameAsc();
    Optional<Dish> findByNameIgnoreCase(String name);
    List<Dish> findByKitchenIdAndActiveTrueAndArchivedFalseOrderByNameAsc(Long kitchenId);
}
