package com.example.springbootdemo.service;

import com.example.springbootdemo.dto.request.RunCodeRequest;
import com.example.springbootdemo.dto.response.RunResultDto;
import com.example.springbootdemo.security.AuthenticatedUser;

public interface JudgeService {

    /** Runs the sandboxed judge for a submission and persists the result. Fire-and-forget/async. */
    void judge(Long submissionId);

    /** Runs code against only the sample test cases, synchronously, with no persistence — "Run" not "Submit". */
    RunResultDto runSamples(AuthenticatedUser user, RunCodeRequest request);
}
