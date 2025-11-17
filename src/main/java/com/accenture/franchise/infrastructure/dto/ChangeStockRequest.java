package com.accenture.franchise.infrastructure.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeStockRequest {
    @NotBlank(message = "Operation is required (increment|decrement|assign)")
    private String operation;

    @Min(value = 0, message = "Value must be >= 0")
    private int value;
}