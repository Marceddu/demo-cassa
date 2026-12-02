package com.example.demo.repo;

import com.example.demo.model.OrderOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderOptionRepository extends JpaRepository<OrderOption, Long> {
    List<OrderOption> findByActiveTrueAndArchivedFalseOrderBySortOrderAscLabelAsc();
    List<OrderOption> findByArchivedFalseOrderBySortOrderAscLabelAsc();
    List<OrderOption> findAllByOrderBySortOrderAscLabelAsc();
    Optional<OrderOption> findByLabelIgnoreCase(String label);
}
