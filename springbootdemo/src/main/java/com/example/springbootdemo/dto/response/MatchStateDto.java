package com.example.springbootdemo.dto.response;

import com.example.springbootdemo.domain.enums.MatchMode;
import com.example.springbootdemo.domain.enums.MatchStatus;
import java.util.List;

public record MatchStateDto(
        Long id,
        MatchMode mode,
        MatchStatus status,
        String roomCode,
        Long hostUserId,
        Long problemId,
        String problemTitle,
        Integer durationSeconds,
        Long startedAtEpochMs,
        List<MatchParticipantDto> participants) {}
