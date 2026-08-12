package com.example.springbootdemo.dto.response;

/**
 * `input`/`expectedOutput`/`actual` are null for hidden cases — only pass/fail is revealed, so
 * Run still leaves some real test coverage exclusively for Submit.
 */
public record RunCaseResultDto(
        boolean hidden, String input, String expectedOutput, boolean passed, String actual, String error) {}
