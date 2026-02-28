package com.example.demo.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class BinRequest {
    @NotBlank
    public String binCode;

    @NotBlank
    public String type; // "REAL" or "SIM"

    public Long zoneId; // nullable

    @NotNull
    public Double lat;

    @NotNull
    public Double lng;

    public LocalDate installationDate;
    public Boolean isActive;
    public String notes;
}