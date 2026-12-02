package com.example.demo.dto;

import java.math.BigDecimal;
import java.util.List;

public class OrderItemResponseDto {
    public Long id;
    public Integer position;
    public Long dishId;
    public Long kitchenId;
    public String kitchenName;
    public String name;
    public Integer qty;
    public BigDecimal unitPrice;
    public BigDecimal lineTotal;
    public Integer weightGrams;
    public String itemNote;
    public List<Long> optionIds;
    public List<String> optionLabels;
}
