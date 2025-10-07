package com.example.springai.model;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record ClassificationRequest(
        @NotBlank String text,
        @NotEmpty List<@NotBlank String> labels,
        String instructions) {
}

