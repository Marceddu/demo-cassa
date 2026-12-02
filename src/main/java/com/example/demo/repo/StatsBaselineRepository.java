package com.example.demo.repo;

import com.example.demo.model.StatsBaseline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StatsBaselineRepository extends JpaRepository<StatsBaseline, Long> {
    Optional<StatsBaseline> findTopByScopeAndSalesSessionIdOrderByCreatedAtDescIdDesc(String scope, Long salesSessionId);
    List<StatsBaseline> findAllByOrderByCreatedAtDescIdDesc();
}
