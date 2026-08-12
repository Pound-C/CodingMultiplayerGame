package com.example.springbootdemo.dto.request;

import jakarta.validation.constraints.NotNull;

public record SingleMatchCreateRequest(@NotNull Long problemId) {}
