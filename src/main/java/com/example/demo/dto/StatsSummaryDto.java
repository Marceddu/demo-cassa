package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public class StatsSummaryDto {
    public OffsetDateTime generatedAt;
    public String scope;
    public Long salesSessionId;
    public String sessionName;

    public long totalOrders;
    public long totalDishes;
    public BigDecimal totalRevenue = BigDecimal.ZERO;

    public long cancelledOrders;
    public BigDecimal cancelledRevenue = BigDecimal.ZERO;

    public long newOrders;
    public long inProgressOrders;
    public long readyOrders;
    public long doneOrders;

    public Map<String, Long> dishCounters;
    public List<KitchenStatsDto> kitchenBreakdown;
    public List<DishStatsDto> dishDetails;

    public boolean baselineApplied;
    public OffsetDateTime baselineAt;
    public String baselineNote;
    public long sinceBaselineOrders;
    public long sinceBaselineDishes;
    public BigDecimal sinceBaselineRevenue = BigDecimal.ZERO;
    public long sinceBaselineCancelledOrders;
    public BigDecimal sinceBaselineCancelledRevenue = BigDecimal.ZERO;
    public Map<String, Long> sinceBaselineDishCounters;
    public List<KitchenStatsDto> sinceBaselineKitchenBreakdown;

    public static class KitchenStatsDto {
        public Long kitchenId;
        public String kitchenName;
        public long kitchenOrdersCount;
        public long cancelledKitchenOrdersCount;
        public long itemsCount;
        public BigDecimal revenue = BigDecimal.ZERO;
        public BigDecimal cancelledRevenue = BigDecimal.ZERO;
        public long totalWeightGrams;
    }

    public static class DishStatsDto {
        public Long dishId;
        public String dishName;
        public Long kitchenId;
        public String kitchenName;
        public long qty;
        public BigDecimal revenue = BigDecimal.ZERO;
        public long totalWeightGrams;
    }
}
