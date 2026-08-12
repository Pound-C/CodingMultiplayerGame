package com.example.springbootdemo.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ProblemRejectRequest(@NotBlank String note) {}
