package com.example.springbootdemo.dto.response;

public record ProfileStatsDto(
        Long userId,
        String username,
        Integer rating,
        long leaderboardRank,
        long matchesPlayed,
        long wins,
        double winRate,
        long problemsSolved) {}
