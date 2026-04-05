package com.example.opsassistant.model;

import jakarta.validation.constraints.NotBlank;

public record CreateRequestDto(
        @NotBlank String title,
        @NotBlank String description,
        String location
) {}