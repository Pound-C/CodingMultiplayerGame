package com.example.springbootdemo.judge;

import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.TestCase;
import com.example.springbootdemo.domain.enums.Language;
import java.util.List;

/**
 * Generates a self-contained driver source file for one language: the user's submitted code
 * plus generated test-invocation code with each test case's input/expected values baked in as
 * literals. The driver prints one {@code CASE|...} line per test case and a {@code SUMMARY|...}
 * line at the end (see {@link OutputParser} for the wire format).
 */
public interface HarnessBuilder {

    Language language();

    /** File name the source must be written as inside the sandbox (matches the image's run.sh). */
    String fileName();

    String build(Problem problem, String userSourceCode, List<TestCase> testCases);
}
