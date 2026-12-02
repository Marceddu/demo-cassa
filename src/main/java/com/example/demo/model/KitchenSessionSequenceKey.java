package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class KitchenSessionSequenceKey implements Serializable {

    @Column(name = "sales_session_id", nullable = false)
    private Long salesSessionId;

    @Column(name = "kitchen_id", nullable = false)
    private Long kitchenId;

    public KitchenSessionSequenceKey() {}

    public KitchenSessionSequenceKey(Long salesSessionId, Long kitchenId) {
        this.salesSessionId = salesSessionId;
        this.kitchenId = kitchenId;
    }

    public Long getSalesSessionId() { return salesSessionId; }
    public void setSalesSessionId(Long salesSessionId) { this.salesSessionId = salesSessionId; }
    public Long getKitchenId() { return kitchenId; }
    public void setKitchenId(Long kitchenId) { this.kitchenId = kitchenId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KitchenSessionSequenceKey that)) return false;
        return Objects.equals(salesSessionId, that.salesSessionId) && Objects.equals(kitchenId, that.kitchenId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(salesSessionId, kitchenId);
    }
}
