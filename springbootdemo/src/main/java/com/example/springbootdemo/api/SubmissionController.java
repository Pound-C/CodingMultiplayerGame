package com.example.springbootdemo.api;

import com.example.springbootdemo.dto.request.RunCodeRequest;
import com.example.springbootdemo.dto.request.SubmissionCreateRequest;
import com.example.springbootdemo.dto.response.RunResultDto;
import com.example.springbootdemo.dto.response.SubmissionResultDto;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.JudgeService;
import com.example.springbootdemo.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;
    private final JudgeService judgeService;

    /** Sample-only, synchronous, not persisted — for the "Run" button (as opposed to "Submit"). */
    @PostMapping("/run")
    public RunResultDto run(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody RunCodeRequest request) {
        return judgeService.runSamples(user, request);
    }

    @PostMapping
    public ResponseEntity<SubmissionResultDto> submit(
            @AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody SubmissionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(submissionService.submit(user, request));
    }

    @GetMapping("/{id}")
    public SubmissionResultDto getResult(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return submissionService.getResult(user, id);
    }
}
