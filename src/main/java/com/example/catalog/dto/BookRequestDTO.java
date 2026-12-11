package com.example.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;

public record BookRequestDTO(
    @NotBlank String isbn,
    @NotBlank String title,
    @NotBlank String author,
    @Min(0) int year
) {}