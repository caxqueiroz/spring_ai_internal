package com.example.springai.model;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record NerRequest(
        @NotBlank String text,
        @NotEmpty List<@NotBlank String> entities,
        String formatInstruction) {
}

