package com.example.springbootdemo.dto.response;

import com.example.springbootdemo.domain.enums.Difficulty;
import com.example.springbootdemo.domain.enums.ProblemStatus;
import java.time.Instant;

public record ProblemAdminDto(
        Long id,
        String slug,
        String title,
        Difficulty difficulty,
        ProblemStatus status,
        Long submittedByUserId,
        String submittedByUsername,
        Long reviewedByUserId,
        Instant reviewedAt,
        String reviewNote,
        Instant createdAt) {}
