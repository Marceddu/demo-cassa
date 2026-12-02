package com.example.demo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OrderRequestDto {
    public String id;

    @Size(max = 60, message = "must be <= 60 characters")
    public String tableNo;

    @Size(max = 1000, message = "must be <= 1000 characters")
    public String notes;

    @Pattern(regexp = "NEW|IN_PROGRESS|READY|DONE", message = "must be one of NEW, IN_PROGRESS, READY, DONE")
    public String status;

    @Size(max = 128, message = "must be <= 128 characters")
    public String idempotencyKey;

    @Size(max = 128, message = "must be <= 128 characters")
    public String clientRequestId;

    public List<@Valid OrderItemDto> items;
}
