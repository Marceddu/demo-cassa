package com.example.demo.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "print_jobs")
public class PrintJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kitchen_order_id", nullable = false)
    private KitchenOrder kitchenOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kitchen_id", nullable = false)
    private Kitchen kitchen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrintJobType jobType = PrintJobType.AUTO;

    @Column(nullable = false)
    private int copies = 2;

    @Column(nullable = false)
    private int copiesSent = 0;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payloadText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrintJobStatus status = PrintJobStatus.PENDING;

    @Column(nullable = false)
    private int attempts = 0;

    @Column(nullable = false)
    private int maxAttempts = 5;

    private OffsetDateTime nextAttemptAt;

    @Column(length = 500)
    private String lastError;

    private OffsetDateTime printedAt;

    @Column(unique = true, length = 80)
    private String autoDedupKey;

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (nextAttemptAt == null) nextAttemptAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public KitchenOrder getKitchenOrder() { return kitchenOrder; }
    public void setKitchenOrder(KitchenOrder kitchenOrder) { this.kitchenOrder = kitchenOrder; }
    public Kitchen getKitchen() { return kitchen; }
    public void setKitchen(Kitchen kitchen) { this.kitchen = kitchen; }
    public PrintJobType getJobType() { return jobType; }
    public void setJobType(PrintJobType jobType) { this.jobType = jobType; }
    public int getCopies() { return copies; }
    public void setCopies(int copies) { this.copies = copies; }
    public int getCopiesSent() { return copiesSent; }
    public void setCopiesSent(int copiesSent) { this.copiesSent = copiesSent; }
    public String getPayloadText() { return payloadText; }
    public void setPayloadText(String payloadText) { this.payloadText = payloadText; }
    public PrintJobStatus getStatus() { return status; }
    public void setStatus(PrintJobStatus status) { this.status = status; }
    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    public int getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(int maxAttempts) { this.maxAttempts = maxAttempts; }
    public OffsetDateTime getNextAttemptAt() { return nextAttemptAt; }
    public void setNextAttemptAt(OffsetDateTime nextAttemptAt) { this.nextAttemptAt = nextAttemptAt; }
    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }
    public OffsetDateTime getPrintedAt() { return printedAt; }
    public void setPrintedAt(OffsetDateTime printedAt) { this.printedAt = printedAt; }
    public String getAutoDedupKey() { return autoDedupKey; }
    public void setAutoDedupKey(String autoDedupKey) { this.autoDedupKey = autoDedupKey; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
