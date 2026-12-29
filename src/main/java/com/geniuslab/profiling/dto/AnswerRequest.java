package com.geniuslab.profiling.dto;

import jakarta.validation.constraints.NotBlank;

public record AnswerRequest(@NotBlank String question, @NotBlank String value) {
}
