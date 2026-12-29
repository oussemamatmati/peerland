package com.geniuslab.profiling.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ProfileRequest(
        @NotBlank String firstname,
        @NotBlank String lastname,
        @Email String email,
        String level,
        Long accountId) {
}
