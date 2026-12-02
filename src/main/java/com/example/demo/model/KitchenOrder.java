package com.example.demo.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "kitchen_orders")
public class KitchenOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_order_id", nullable = false)
    private CustomerOrderV2 customerOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kitchen_id", nullable = false)
    private Kitchen kitchen;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_session_id", nullable = false)
    private SalesSession salesSession;

    @Column(nullable = false)
    private Long progressiveNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KitchenOrderStatus status = KitchenOrderStatus.NEW;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private KitchenOrderStatus previousStatus;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal kitchenTotalAmount = BigDecimal.ZERO;

    private OffsetDateTime cancelledAt;

    @Column(length = 300)
    private String cancelReason;

    @Column(nullable = false)
    private boolean deletedByParent = false;

    private OffsetDateTime restoredAt;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    @PrePersist
    void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        if (status == null) status = KitchenOrderStatus.NEW;
        if (kitchenTotalAmount == null) kitchenTotalAmount = BigDecimal.ZERO;
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public CustomerOrderV2 getCustomerOrder() { return customerOrder; }
    public void setCustomerOrder(CustomerOrderV2 customerOrder) { this.customerOrder = customerOrder; }
    public Kitchen getKitchen() { return kitchen; }
    public void setKitchen(Kitchen kitchen) { this.kitchen = kitchen; }
    public SalesSession getSalesSession() { return salesSession; }
    public void setSalesSession(SalesSession salesSession) { this.salesSession = salesSession; }
    public Long getProgressiveNumber() { return progressiveNumber; }
    public void setProgressiveNumber(Long progressiveNumber) { this.progressiveNumber = progressiveNumber; }
    public KitchenOrderStatus getStatus() { return status; }
    public void setStatus(KitchenOrderStatus status) { this.status = status; }
    public KitchenOrderStatus getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(KitchenOrderStatus previousStatus) { this.previousStatus = previousStatus; }
    public BigDecimal getKitchenTotalAmount() { return kitchenTotalAmount; }
    public void setKitchenTotalAmount(BigDecimal kitchenTotalAmount) { this.kitchenTotalAmount = kitchenTotalAmount; }
    public OffsetDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(OffsetDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }
    public boolean isDeletedByParent() { return deletedByParent; }
    public void setDeletedByParent(boolean deletedByParent) { this.deletedByParent = deletedByParent; }
    public OffsetDateTime getRestoredAt() { return restoredAt; }
    public void setRestoredAt(OffsetDateTime restoredAt) { this.restoredAt = restoredAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
}
