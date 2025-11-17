package com.accenture.franchise.infrastructure.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class CreateProductRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @Min(value = 0, message = "Stock must be >= 0")
    private int stock;
}