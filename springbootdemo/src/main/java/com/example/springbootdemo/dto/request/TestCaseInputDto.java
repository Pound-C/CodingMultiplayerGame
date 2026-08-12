package com.example.springbootdemo.dto.request;

import jakarta.validation.constraints.NotBlank;

public record TestCaseInputDto(@NotBlank String input, @NotBlank String expectedOutput, boolean isSample, int orderIndex) {}
