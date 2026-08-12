package com.example.springbootdemo.dto.response;

public record LeaderboardEntryDto(Integer rank, Long userId, String username, Integer rating) {}
