package com.example.demo.repo;

import com.example.demo.model.MenuSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuSnapshotRepository extends JpaRepository<MenuSnapshot, Long> {
    List<MenuSnapshot> findBySalesSessionIdOrderByCreatedAtDescIdDesc(Long salesSessionId);
    List<MenuSnapshot> findAllByOrderByCreatedAtDescIdDesc();
}
