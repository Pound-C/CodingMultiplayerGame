package com.example.springbootdemo.dto.response;

import com.example.springbootdemo.domain.enums.Difficulty;
import java.util.List;

public record ProblemDetailDto(
        Long id,
        String slug,
        String title,
        String statementMarkdown,
        Difficulty difficulty,
        String functionName,
        String paramsJson,
        String returnType,
        String javaStub,
        String pythonStub,
        String jsStub,
        Integer timeLimitMs,
        List<TestCaseSampleDto> samples) {}
