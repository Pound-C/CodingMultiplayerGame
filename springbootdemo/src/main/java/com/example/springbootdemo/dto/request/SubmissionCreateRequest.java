package com.example.springbootdemo.dto.request;

import com.example.springbootdemo.domain.enums.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubmissionCreateRequest(
        @NotNull Long problemId,
        @NotNull Language language,
        @NotBlank String sourceCode,
        /** Optional: present when submitting inside a Duel/Lobby match. */
        Long matchId) {}
