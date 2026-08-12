package com.example.springbootdemo.dto.response;

import com.example.springbootdemo.domain.enums.MatchMode;

public record MatchHistoryEntryDto(
        Long matchId,
        MatchMode mode,
        String problemTitle,
        Integer ratingBefore,
        Integer ratingAfter,
        Integer rank,
        Long playedAtEpochMs) {}
