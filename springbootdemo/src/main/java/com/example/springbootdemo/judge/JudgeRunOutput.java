package com.example.springbootdemo.judge;

import java.util.List;

public record JudgeRunOutput(int total, int passed, List<CaseOutcome> cases) {
    public static JudgeRunOutput empty() {
        return new JudgeRunOutput(0, 0, List.of());
    }
}
