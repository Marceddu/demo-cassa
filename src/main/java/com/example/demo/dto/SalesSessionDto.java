package com.example.demo.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Map;

public class SalesSessionDto {
    public Long id;
    public String name;
    public String status;
    public boolean active;
    public LocalDate businessDate;
    public String notes;
    public String closedBy;
    public Long lastDailyNumber;
    public OffsetDateTime openedAt;
    public OffsetDateTime closedAt;
    public long visibleKitchenOrdersCount;
    public Map<Long, Long> kitchenProgressives;
}
