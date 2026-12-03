package com.example.product_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank
        @Size(max=150)
        String name,

        @NotBlank
        @Size(max=200)
        String description,

        @NotBlank
        @Size(max=80)
        String category,

        @NotNull
        @DecimalMin(value="0.01")
        BigDecimal price,

        String imageUrl
) { }
