package com.example.springbootdemo.dto.response;

import java.util.List;

public record RunResultDto(boolean ranSuccessfully, String errorMessage, List<RunCaseResultDto> cases) {}
