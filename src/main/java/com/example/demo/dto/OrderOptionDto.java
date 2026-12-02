package com.example.demo.dto;

import java.time.OffsetDateTime;

public class OrderOptionDto {
    public Long id;
    public String label;
    public Boolean active;
    public Integer sortOrder;
    public Boolean archived;
    public OffsetDateTime archivedAt;
}
