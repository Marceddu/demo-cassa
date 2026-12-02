package com.example.demo.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "sales_sessions")
public class SalesSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private OffsetDateTime openedAt;

    private OffsetDateTime closedAt;

    @Column(nullable = false)
    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SalesSessionStatus status = SalesSessionStatus.OPEN;

    private LocalDate businessDate;

    @Column(length = 500)
    private String notes;

    @Column(length = 100)
    private String closedBy;

    @Column(nullable = false)
    private Long lastDailyNumber = 0L;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    @PrePersist
    void prePersist() {
        if (openedAt == null) openedAt = OffsetDateTime.now();
        if (status == null) status = SalesSessionStatus.OPEN;
        if (lastDailyNumber == null) lastDailyNumber = 0L;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public OffsetDateTime getOpenedAt() { return openedAt; }
    public void setOpenedAt(OffsetDateTime openedAt) { this.openedAt = openedAt; }
    public OffsetDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(OffsetDateTime closedAt) { this.closedAt = closedAt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public SalesSessionStatus getStatus() { return status; }
    public void setStatus(SalesSessionStatus status) { this.status = status; }
    public LocalDate getBusinessDate() { return businessDate; }
    public void setBusinessDate(LocalDate businessDate) { this.businessDate = businessDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getClosedBy() { return closedBy; }
    public void setClosedBy(String closedBy) { this.closedBy = closedBy; }
    public Long getLastDailyNumber() { return lastDailyNumber; }
    public void setLastDailyNumber(Long lastDailyNumber) { this.lastDailyNumber = lastDailyNumber; }
    public Long getVersion() { return version; }
}
