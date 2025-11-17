package com.accenture.franchise.infrastructure.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class CreateFranchiseRequest {
    @NotBlank(message = "Name is required")
    private String name;
}