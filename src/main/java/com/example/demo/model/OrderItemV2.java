package com.example.demo.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "order_items_v2")
public class OrderItemV2 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_order_id", nullable = false)
    private CustomerOrderV2 customerOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kitchen_order_id", nullable = false)
    private KitchenOrder kitchenOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kitchen_id", nullable = false)
    private Kitchen kitchen;

    @Column(nullable = false)
    private Long dishId;

    @Column(nullable = false, length = 160)
    private String dishNameSnapshot;

    @Column(length = 120)
    private String kitchenNameSnapshot;

    @Column(nullable = false)
    private Integer qty;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPriceSnapshot;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    private Integer weightGramsSnapshot;

    @Column(length = 1000)
    private String itemNote;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void p() {
        createdAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public CustomerOrderV2 getCustomerOrder() { return customerOrder; }
    public void setCustomerOrder(CustomerOrderV2 customerOrder) { this.customerOrder = customerOrder; }
    public KitchenOrder getKitchenOrder() { return kitchenOrder; }
    public void setKitchenOrder(KitchenOrder kitchenOrder) { this.kitchenOrder = kitchenOrder; }
    public Kitchen getKitchen() { return kitchen; }
    public void setKitchen(Kitchen kitchen) { this.kitchen = kitchen; }
    public Long getDishId() { return dishId; }
    public void setDishId(Long dishId) { this.dishId = dishId; }
    public String getDishNameSnapshot() { return dishNameSnapshot; }
    public void setDishNameSnapshot(String dishNameSnapshot) { this.dishNameSnapshot = dishNameSnapshot; }
    public String getKitchenNameSnapshot() { return kitchenNameSnapshot; }
    public void setKitchenNameSnapshot(String kitchenNameSnapshot) { this.kitchenNameSnapshot = kitchenNameSnapshot; }
    public Integer getQty() { return qty; }
    public void setQty(Integer qty) { this.qty = qty; }
    public BigDecimal getUnitPriceSnapshot() { return unitPriceSnapshot; }
    public void setUnitPriceSnapshot(BigDecimal unitPriceSnapshot) { this.unitPriceSnapshot = unitPriceSnapshot; }
    public BigDecimal getLineTotal() { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    public Integer getWeightGramsSnapshot() { return weightGramsSnapshot; }
    public void setWeightGramsSnapshot(Integer weightGramsSnapshot) { this.weightGramsSnapshot = weightGramsSnapshot; }
    public String getItemNote() { return itemNote; }
    public void setItemNote(String itemNote) { this.itemNote = itemNote; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
