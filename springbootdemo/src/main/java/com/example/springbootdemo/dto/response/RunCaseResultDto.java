package com.example.springbootdemo.dto.response;

public record RunCaseResultDto(String input, String expectedOutput, boolean passed, String actual, String error) {}
