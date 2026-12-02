package com.example.demo.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "customer_orders")
public class CustomerOrderV2 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, length = 36)
    private String publicId;

    @Column(name = "idempotency_key", unique = true, length = 128)
    private String idempotencyKey;

    @Column(name = "request_hash", length = 64)
    private String requestHash;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_session_id", nullable = false)
    private SalesSession salesSession;

    private Long dailyNumber;

    @Column(length = 60)
    private String tableName;

    @Column(length = 1000)
    private String orderNote;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.NEW;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal grossTotalAmount = BigDecimal.ZERO;

    private OffsetDateTime deletedAt;

    @Column(length = 300)
    private String deletedReason;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private OrderStatus previousStatus;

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
        if (publicId == null || publicId.isBlank()) publicId = UUID.randomUUID().toString();
        if (status == null) status = OrderStatus.NEW;
        if (totalAmount == null) totalAmount = BigDecimal.ZERO;
        if (grossTotalAmount == null) grossTotalAmount = BigDecimal.ZERO;
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
    public void setPublicId(String publicId) { this.publicId = publicId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public String getRequestHash() { return requestHash; }
    public void setRequestHash(String requestHash) { this.requestHash = requestHash; }
    public SalesSession getSalesSession() { return salesSession; }
    public void setSalesSession(SalesSession salesSession) { this.salesSession = salesSession; }
    public Long getDailyNumber() { return dailyNumber; }
    public void setDailyNumber(Long dailyNumber) { this.dailyNumber = dailyNumber; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public String getOrderNote() { return orderNote; }
    public void setOrderNote(String orderNote) { this.orderNote = orderNote; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getGrossTotalAmount() { return grossTotalAmount; }
    public void setGrossTotalAmount(BigDecimal grossTotalAmount) { this.grossTotalAmount = grossTotalAmount; }
    public OffsetDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(OffsetDateTime deletedAt) { this.deletedAt = deletedAt; }
    public String getDeletedReason() { return deletedReason; }
    public void setDeletedReason(String deletedReason) { this.deletedReason = deletedReason; }
    public OrderStatus getPreviousStatus() { return previousStatus; }
    public void setPreviousStatus(OrderStatus previousStatus) { this.previousStatus = previousStatus; }
    public OffsetDateTime getRestoredAt() { return restoredAt; }
    public void setRestoredAt(OffsetDateTime restoredAt) { this.restoredAt = restoredAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
}
