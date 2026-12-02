package com.example.demo.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "kitchen_session_sequences")
public class KitchenSessionSequence {

    @EmbeddedId
    private KitchenSessionSequenceKey id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("salesSessionId")
    @JoinColumn(name = "sales_session_id", nullable = false)
    private SalesSession salesSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("kitchenId")
    @JoinColumn(name = "kitchen_id", nullable = false)
    private Kitchen kitchen;

    @Column(nullable = false)
    private Long currentValue = 0L;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = OffsetDateTime.now();
    }

    public KitchenSessionSequenceKey getId() { return id; }
    public void setId(KitchenSessionSequenceKey id) { this.id = id; }
    public SalesSession getSalesSession() { return salesSession; }
    public void setSalesSession(SalesSession salesSession) { this.salesSession = salesSession; }
    public Kitchen getKitchen() { return kitchen; }
    public void setKitchen(Kitchen kitchen) { this.kitchen = kitchen; }
    public Long getCurrentValue() { return currentValue; }
    public void setCurrentValue(Long currentValue) { this.currentValue = currentValue; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
