package com.example.springbootdemo.dto.response;

import com.example.springbootdemo.domain.enums.Difficulty;

public record ProblemSummaryDto(Long id, String slug, String title, Difficulty difficulty) {}
