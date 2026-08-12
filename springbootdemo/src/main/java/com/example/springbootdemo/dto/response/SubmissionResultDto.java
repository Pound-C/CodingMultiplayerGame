package com.example.springbootdemo.dto.response;

import com.example.springbootdemo.domain.enums.SubmissionStatus;

public record SubmissionResultDto(
        Long id,
        SubmissionStatus status,
        Integer totalTests,
        Integer passedTests,
        Long runtimeMs,
        String failMessage) {}
