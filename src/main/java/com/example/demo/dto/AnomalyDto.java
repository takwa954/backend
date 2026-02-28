package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class AnomalyDto {
    public Long id;
    public Long binId;
    public String anomalyType;
    public BigDecimal score;
    public String details;
    public Instant startTime;
    public Instant endTime;
    public Instant detectedAt;
    public String modelName;
    public boolean active;
}