package com.example.demo.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "stats_snapshots")
public class StatsSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private long totalOrders;

    @Column(nullable = false)
    private long totalDishes;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalRevenue = BigDecimal.ZERO;

    @Column(nullable = false)
    private long newOrders;

    @Column(nullable = false)
    private long inProgressOrders;

    @Column(nullable = false)
    private long readyOrders;

    @Column(nullable = false)
    private long doneOrders;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String dishCounters;

    private Long salesSessionId;

    @Column(nullable = false, length = 20)
    private String scope = "EVENT";

    @Column(length = 120)
    private String sessionName;

    @Column(nullable = false)
    private long cancelledOrders;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cancelledRevenue = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String kitchenBreakdown;

    @PrePersist
    public void prePersist() {
        this.createdAt = OffsetDateTime.now();
        if (this.scope == null) this.scope = "EVENT";
        if (this.totalRevenue == null) this.totalRevenue = BigDecimal.ZERO;
        if (this.cancelledRevenue == null) this.cancelledRevenue = BigDecimal.ZERO;
    }

    public Long getId() { return id; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(long totalOrders) { this.totalOrders = totalOrders; }
    public long getTotalDishes() { return totalDishes; }
    public void setTotalDishes(long totalDishes) { this.totalDishes = totalDishes; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    public long getNewOrders() { return newOrders; }
    public void setNewOrders(long newOrders) { this.newOrders = newOrders; }
    public long getInProgressOrders() { return inProgressOrders; }
    public void setInProgressOrders(long inProgressOrders) { this.inProgressOrders = inProgressOrders; }
    public long getReadyOrders() { return readyOrders; }
    public void setReadyOrders(long readyOrders) { this.readyOrders = readyOrders; }
    public long getDoneOrders() { return doneOrders; }
    public void setDoneOrders(long doneOrders) { this.doneOrders = doneOrders; }
    public String getDishCounters() { return dishCounters; }
    public void setDishCounters(String dishCounters) { this.dishCounters = dishCounters; }
    public Long getSalesSessionId() { return salesSessionId; }
    public void setSalesSessionId(Long salesSessionId) { this.salesSessionId = salesSessionId; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public String getSessionName() { return sessionName; }
    public void setSessionName(String sessionName) { this.sessionName = sessionName; }
    public long getCancelledOrders() { return cancelledOrders; }
    public void setCancelledOrders(long cancelledOrders) { this.cancelledOrders = cancelledOrders; }
    public BigDecimal getCancelledRevenue() { return cancelledRevenue; }
    public void setCancelledRevenue(BigDecimal cancelledRevenue) { this.cancelledRevenue = cancelledRevenue; }
    public String getKitchenBreakdown() { return kitchenBreakdown; }
    public void setKitchenBreakdown(String kitchenBreakdown) { this.kitchenBreakdown = kitchenBreakdown; }
}
