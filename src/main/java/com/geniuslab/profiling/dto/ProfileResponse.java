package com.geniuslab.profiling.dto;

import java.util.List;

public record ProfileResponse(
        Long id,
        Long accountId,
        String email,
        String firstname,
        String lastname,
        String level,
        List<AnswerResponse> answers) {
}
