package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class OrderResponseDto {
    public String id;
    public Long customerOrderId;
    public Long salesSessionId;
    public Long dailyNumber;
    public String tableNo;
    public String notes;
    public String status;
    public Integer totalItems;
    public BigDecimal totalAmount;
    public BigDecimal grossTotalAmount;
    public String idempotencyKey;
    public boolean idempotentReplay;
    public OffsetDateTime deletedAt;
    public String deletedReason;
    public OffsetDateTime createdAt;
    public OffsetDateTime updatedAt;
    public List<OrderItemResponseDto> items;
    public List<KitchenOrderSummaryDto> kitchenOrders;

    public static class KitchenOrderSummaryDto {
        public Long id;
        public Long kitchenId;
        public String kitchenName;
        public Long progressiveNumber;
        public String status;
        public BigDecimal kitchenTotalAmount;
        public String printStatus;
    }
}
