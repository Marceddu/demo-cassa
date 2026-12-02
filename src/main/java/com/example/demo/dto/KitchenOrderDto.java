package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class KitchenOrderDto {
    public Long id;
    public Long customerOrderId;
    public String orderPublicId;
    public Long salesSessionId;
    public Long dailyNumber;
    public Long kitchenId;
    public String kitchenName;
    public Long progressiveNumber;
    public String status;
    public BigDecimal kitchenTotalAmount;
    public OffsetDateTime cancelledAt;
    public String cancelReason;
    public OffsetDateTime createdAt;
    public OffsetDateTime updatedAt;
    public String totalWeightFormatted;
    public String tableNo;
    public String orderNote;
    public String printStatus;
    public String lastPrintError;
    public List<KitchenOrderItemDto> items;

    public static class KitchenOrderItemDto {
        public Integer qty;
        public String dishName;
        public String itemNote;
        public Integer weightGrams;
        public List<String> optionLabels;
    }
}
