package com.example.demo.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "stats_baselines")
public class StatsBaseline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String scope;

    private Long salesSessionId;

    @Column(length = 300)
    private String note;

    @Column(nullable = false)
    private long baselineOrders;

    @Column(nullable = false)
    private long baselineDishes;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baselineRevenue = BigDecimal.ZERO;

    @Column(nullable = false)
    private long baselineCancelledOrders;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baselineCancelledRevenue = BigDecimal.ZERO;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String baselineKitchenBreakdown;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String baselineDishCounters;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public Long getSalesSessionId() { return salesSessionId; }
    public void setSalesSessionId(Long salesSessionId) { this.salesSessionId = salesSessionId; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public long getBaselineOrders() { return baselineOrders; }
    public void setBaselineOrders(long baselineOrders) { this.baselineOrders = baselineOrders; }
    public long getBaselineDishes() { return baselineDishes; }
    public void setBaselineDishes(long baselineDishes) { this.baselineDishes = baselineDishes; }
    public BigDecimal getBaselineRevenue() { return baselineRevenue; }
    public void setBaselineRevenue(BigDecimal baselineRevenue) { this.baselineRevenue = baselineRevenue; }
    public long getBaselineCancelledOrders() { return baselineCancelledOrders; }
    public void setBaselineCancelledOrders(long baselineCancelledOrders) { this.baselineCancelledOrders = baselineCancelledOrders; }
    public BigDecimal getBaselineCancelledRevenue() { return baselineCancelledRevenue; }
    public void setBaselineCancelledRevenue(BigDecimal baselineCancelledRevenue) { this.baselineCancelledRevenue = baselineCancelledRevenue; }
    public String getBaselineKitchenBreakdown() { return baselineKitchenBreakdown; }
    public void setBaselineKitchenBreakdown(String baselineKitchenBreakdown) { this.baselineKitchenBreakdown = baselineKitchenBreakdown; }
    public String getBaselineDishCounters() { return baselineDishCounters; }
    public void setBaselineDishCounters(String baselineDishCounters) { this.baselineDishCounters = baselineDishCounters; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
