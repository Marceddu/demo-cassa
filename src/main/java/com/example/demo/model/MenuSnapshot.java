package com.example.demo.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "menu_snapshots")
public class MenuSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long salesSessionId;

    @Column(nullable = false, length = 160)
    private String label;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String itemsJson;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public Long getSalesSessionId() { return salesSessionId; }
    public void setSalesSessionId(Long salesSessionId) { this.salesSessionId = salesSessionId; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getItemsJson() { return itemsJson; }
    public void setItemsJson(String itemsJson) { this.itemsJson = itemsJson; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
