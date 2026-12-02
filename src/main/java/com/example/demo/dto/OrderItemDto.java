package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OrderItemDto {
    public Long id;

    @NotNull(message = "must be provided")
    public Long dishId;

    public Integer position;

    @NotNull(message = "must be provided")
    @Positive(message = "must be > 0")
    public Integer qty;

    @Size(max = 1000, message = "must be <= 1000 characters")
    public String itemNote;

    public List<Long> optionIds;
}
