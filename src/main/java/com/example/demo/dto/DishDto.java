package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class DishDto {
    public Long id;
    public String name;
    public BigDecimal price;
    public Boolean active;
    public Boolean archived;
    public OffsetDateTime archivedAt;
    public Long kitchenId;
    public String kitchenName;
    public Integer weightGrams;
}
