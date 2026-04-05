package com.example.opsassistant.model;

import jakarta.validation.constraints.NotBlank;

public record UpdateStatusDto(@NotBlank String status) {}