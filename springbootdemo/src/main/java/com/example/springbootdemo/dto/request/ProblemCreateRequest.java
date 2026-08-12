package com.example.springbootdemo.dto.request;

import com.example.springbootdemo.domain.enums.Difficulty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProblemCreateRequest(
        @NotBlank @Size(max = 64) @Pattern(regexp = "^[a-z0-9-]+$", message = "lowercase letters, digits, and hyphens only")
                String slug,
        @NotBlank @Size(max = 128) String title,
        @NotBlank String statementMarkdown,
        @NotNull Difficulty difficulty,
        @NotBlank String functionName,
        @NotBlank String paramsJson,
        @NotBlank String returnType,
        @NotBlank String javaStub,
        @NotBlank String pythonStub,
        @NotBlank String jsStub,
        @NotEmpty @Valid List<TestCaseInputDto> testCases) {}
