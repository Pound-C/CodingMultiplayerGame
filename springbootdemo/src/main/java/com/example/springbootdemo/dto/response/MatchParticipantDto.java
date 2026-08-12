package com.example.springbootdemo.dto.response;

import com.example.springbootdemo.domain.enums.ParticipantStatus;

public record MatchParticipantDto(
        Long userId,
        String username,
        Integer rating,
        ParticipantStatus status,
        Long finishTimeMs,
        Integer rank) {}
