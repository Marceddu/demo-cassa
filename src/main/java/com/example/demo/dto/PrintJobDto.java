package com.example.demo.dto;

import java.time.OffsetDateTime;

public class PrintJobDto {
    public Long id;
    public Long kitchenOrderId;
    public Long progressiveNumber;
    public Long kitchenId;
    public String kitchenName;
    public String jobType;
    public int copies;
    public int copiesSent;
    public String status;
    public int attempts;
    public int maxAttempts;
    public OffsetDateTime nextAttemptAt;
    public String lastError;
    public OffsetDateTime printedAt;
    public OffsetDateTime createdAt;
    public OffsetDateTime updatedAt;
}
