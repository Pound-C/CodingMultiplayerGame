package com.example.springbootdemo.service.impl;

import com.example.springbootdemo.config.JudgeProperties;
import com.example.springbootdemo.domain.MatchParticipant;
import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.Submission;
import com.example.springbootdemo.domain.TestCase;
import com.example.springbootdemo.domain.enums.Language;
import com.example.springbootdemo.domain.enums.ParticipantStatus;
import com.example.springbootdemo.domain.enums.SubmissionStatus;
import com.example.springbootdemo.dto.request.RunCodeRequest;
import com.example.springbootdemo.dto.response.RunCaseResultDto;
import com.example.springbootdemo.dto.response.RunResultDto;
import com.example.springbootdemo.exception.DataNotFoundException;
import com.example.springbootdemo.judge.CaseOutcome;
import com.example.springbootdemo.judge.CaseStatus;
import com.example.springbootdemo.judge.DockerSandboxRunner;
import com.example.springbootdemo.judge.HarnessBuilder;
import com.example.springbootdemo.judge.JudgeRunOutput;
import com.example.springbootdemo.judge.OutputParser;
import com.example.springbootdemo.judge.SandboxRunResult;
import com.example.springbootdemo.repository.MatchParticipantRepository;
import com.example.springbootdemo.repository.ProblemRepository;
import com.example.springbootdemo.repository.SubmissionRepository;
import com.example.springbootdemo.repository.TestCaseRepository;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.JudgeService;
import com.example.springbootdemo.service.MatchService;
import com.example.springbootdemo.util.Logging;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JudgeServiceImpl implements JudgeService {

    private static final int MAX_FAIL_MESSAGE_LENGTH = 2000;

    private final ILogger logger = new LoggerWrapper(getClass());

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;
    private final MatchParticipantRepository matchParticipantRepository;
    private final List<HarnessBuilder> harnessBuilders;
    private final DockerSandboxRunner dockerSandboxRunner;
    private final JudgeProperties judgeProperties;
    private final MatchService matchService;

    private record SandboxExecution(SandboxRunResult runResult, IOException prepError) {}

    @Override
    @Async("judgeExecutor")
    public void judge(Long submissionId) {
        logger.debug("Judging submission id={}", submissionId);
        Optional<Submission> maybeSubmission = submissionRepository.findByIdWithJudgeContext(submissionId);
        if (maybeSubmission.isEmpty()) {
            logger.warn("Submission not found for judging: id={}", submissionId);
            return;
        }
        Submission submission = maybeSubmission.get();
        Problem problem = submission.getProblem();
        List<TestCase> testCases = testCaseRepository.findByProblemIdOrderByOrderIndexAsc(problem.getId());

        SandboxExecution execution = execute(problem, submission.getLanguage(), submission.getSourceCode(), testCases);
        if (execution.prepError() != null) {
            logger.error("Failed to prepare judge workspace for submission id=" + submissionId, execution.prepError());
            submission.setStatus(SubmissionStatus.INTERNAL_ERROR);
            submission.setFailMessage("Internal error preparing the judge sandbox");
            submission.setJudgedAt(Instant.now());
            submission.setPassedTests(0);
        } else {
            applyResult(submission, testCases, execution.runResult());
        }

        updateParticipantOnGraded(submission);
        submissionRepository.save(submission);
        logger.info("Finished judging submission id={}, status={}", submissionId, submission.getStatus());

        if (submission.getMatch() != null) {
            matchService.onSubmissionGraded(submission);
        }
    }

    @Override
    public RunResultDto runSamples(AuthenticatedUser user, RunCodeRequest request) {
        logger.debug(Logging.logEnter(Logging.mask(user.username()), request.problemId(), request.language()));

        Problem problem = problemRepository
                .findById(request.problemId())
                .orElseThrow(() -> new DataNotFoundException("Problem not found: " + request.problemId()));
        List<TestCase> samples =
                testCaseRepository.findByProblemIdAndIsSampleTrueOrderByOrderIndexAsc(problem.getId());
        List<TestCase> hidden =
                testCaseRepository.findByProblemIdAndIsSampleFalseOrderByOrderIndexAsc(problem.getId());
        // Check about half the hidden cases too (pass/fail only, never their input/output) so Run
        // can't be gamed by hardcoding just the two visible samples — but leave the rest exclusively
        // for Submit, so there's still real coverage you haven't already seen pass.
        int hiddenToCheck = (hidden.size() + 1) / 2;
        List<TestCase> hiddenSubset = hidden.subList(0, Math.min(hiddenToCheck, hidden.size()));

        List<TestCase> runCases = new ArrayList<>(samples);
        runCases.addAll(hiddenSubset);

        SandboxExecution execution = execute(problem, request.language(), request.sourceCode(), runCases);
        RunResultDto result = execution.prepError() != null
                ? new RunResultDto(false, "Internal error preparing the sandbox", List.of())
                : toRunResultDto(execution.runResult(), runCases, samples.size());

        logger.debug(Logging.logExit(result.ranSuccessfully()));
        return result;
    }

    /** Shared by both judge() (persisted, all test cases) and runSamples() (transient, samples only). */
    private SandboxExecution execute(Problem problem, Language language, String sourceCode, List<TestCase> testCases) {
        HarnessBuilder harnessBuilder = harnessBuilders.stream()
                .filter(h -> h.language() == language)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No harness builder for language: " + language));

        Path workDir = null;
        try {
            String source = harnessBuilder.build(problem, sourceCode, testCases);
            workDir = Files.createTempDirectory("leetduel-judge-");
            Files.writeString(workDir.resolve(harnessBuilder.fileName()), source);
            SandboxRunResult runResult =
                    dockerSandboxRunner.run(workDir, imageFor(language), judgeProperties.getTimeoutSeconds());
            return new SandboxExecution(runResult, null);
        } catch (IOException e) {
            return new SandboxExecution(null, e);
        } finally {
            if (workDir != null) {
                deleteRecursively(workDir);
            }
        }
    }

    private void applyResult(Submission submission, List<TestCase> testCases, SandboxRunResult runResult) {
        if (runResult.timedOut()) {
            submission.setStatus(SubmissionStatus.TIME_LIMIT_EXCEEDED);
            submission.setFailMessage("Execution exceeded the time limit");
            submission.setJudgedAt(Instant.now());
            submission.setPassedTests(0);
            return;
        }
        if (runResult.infraError() != null) {
            submission.setStatus(SubmissionStatus.INTERNAL_ERROR);
            submission.setFailMessage("Judge infrastructure error: " + truncate(runResult.infraError()));
            submission.setJudgedAt(Instant.now());
            submission.setPassedTests(0);
            return;
        }
        if (runResult.exitCode() == 42) {
            // Java compile-failure sentinel from docker/judge-java/run.sh.
            submission.setStatus(SubmissionStatus.COMPILE_ERROR);
            submission.setFailMessage(truncate(runResult.stderr()));
            submission.setJudgedAt(Instant.now());
            submission.setPassedTests(0);
            return;
        }

        JudgeRunOutput output = OutputParser.parse(runResult.stdout());
        if (output.total() == 0) {
            boolean looksLikeSyntaxError = runResult.stderr().contains("SyntaxError");
            submission.setStatus(looksLikeSyntaxError ? SubmissionStatus.COMPILE_ERROR : SubmissionStatus.RUNTIME_ERROR);
            submission.setFailMessage(truncate(!runResult.stderr().isBlank() ? runResult.stderr() : runResult.stdout()));
            submission.setJudgedAt(Instant.now());
            submission.setPassedTests(0);
            return;
        }

        long totalRuntimeMs = output.cases().stream().mapToLong(CaseOutcome::elapsedMs).sum();
        submission.setPassedTests(output.passed());
        submission.setRuntimeMs(totalRuntimeMs);
        submission.setJudgedAt(Instant.now());

        if (output.passed() == output.total()) {
            submission.setStatus(SubmissionStatus.ACCEPTED);
            submission.setFailMessage(null);
            return;
        }

        Optional<CaseOutcome> firstError =
                output.cases().stream().filter(c -> c.status() == CaseStatus.ERROR).findFirst();
        if (firstError.isPresent()) {
            submission.setStatus(SubmissionStatus.RUNTIME_ERROR);
            submission.setFailMessage(truncate(describeFailure(testCases, firstError.get())));
            return;
        }

        Optional<CaseOutcome> firstFail =
                output.cases().stream().filter(c -> c.status() == CaseStatus.FAIL).findFirst();
        submission.setStatus(SubmissionStatus.WRONG_ANSWER);
        firstFail.ifPresent(c -> submission.setFailMessage(truncate(describeFailure(testCases, c))));
    }

    private RunResultDto toRunResultDto(SandboxRunResult runResult, List<TestCase> runCases, int sampleCount) {
        if (runResult.timedOut()) {
            return new RunResultDto(false, "Execution exceeded the time limit", List.of());
        }
        if (runResult.infraError() != null) {
            return new RunResultDto(false, "Judge infrastructure error: " + truncate(runResult.infraError()), List.of());
        }
        if (runResult.exitCode() == 42) {
            return new RunResultDto(false, truncate(runResult.stderr()), List.of());
        }

        JudgeRunOutput output = OutputParser.parse(runResult.stdout());
        if (output.total() == 0) {
            String message = !runResult.stderr().isBlank() ? runResult.stderr() : runResult.stdout();
            return new RunResultDto(false, truncate(message), List.of());
        }

        List<RunCaseResultDto> cases = output.cases().stream()
                .map(c -> {
                    boolean isHidden = c.caseNumber() - 1 >= sampleCount;
                    boolean passed = c.status() == CaseStatus.PASS;
                    if (isHidden) {
                        return new RunCaseResultDto(true, null, null, passed, null, null);
                    }
                    TestCase testCase = runCases.get(c.caseNumber() - 1);
                    boolean isError = c.status() == CaseStatus.ERROR;
                    return new RunCaseResultDto(
                            false,
                            testCase.getInput(),
                            testCase.getExpectedOutput(),
                            passed,
                            isError ? null : c.actual(),
                            isError ? c.error() : null);
                })
                .toList();
        return new RunResultDto(true, null, cases);
    }

    /**
     * Every graded submission tied to a match updates that participant's status: SOLVED for an
     * actual ACCEPTED, otherwise SUBMITTED (never downgraded back off SOLVED by a later attempt —
     * though in practice a solve already ends the match before another submission could land).
     */
    private void updateParticipantOnGraded(Submission submission) {
        MatchParticipant participant = submission.getParticipant();
        if (participant == null) {
            return;
        }
        if (submission.getStatus() == SubmissionStatus.ACCEPTED) {
            participant.setStatus(ParticipantStatus.SOLVED);
            if (participant.getMatch() != null && participant.getMatch().getStartedAt() != null) {
                long finishMs =
                        Duration.between(participant.getMatch().getStartedAt(), Instant.now()).toMillis();
                participant.setFinishTimeMs(finishMs);
            }
        } else if (participant.getStatus() != ParticipantStatus.SOLVED) {
            participant.setStatus(ParticipantStatus.SUBMITTED);
        }
        matchParticipantRepository.save(participant);
    }

    private String describeFailure(List<TestCase> testCases, CaseOutcome outcome) {
        TestCase testCase = testCases.get(outcome.caseNumber() - 1);
        if (outcome.status() == CaseStatus.ERROR) {
            return "Input: " + testCase.getInput() + "\nError: " + outcome.error();
        }
        return "Input: " + testCase.getInput()
                + "\nExpected: " + testCase.getExpectedOutput()
                + "\nActual: " + outcome.actual();
    }

    private String imageFor(Language language) {
        return switch (language) {
            case JAVA -> judgeProperties.getDockerImageJava();
            case PYTHON -> judgeProperties.getDockerImagePython();
            case JAVASCRIPT -> judgeProperties.getDockerImageNode();
        };
    }

    private String truncate(String s) {
        if (s == null) {
            return null;
        }
        return s.length() <= MAX_FAIL_MESSAGE_LENGTH ? s : s.substring(0, MAX_FAIL_MESSAGE_LENGTH) + "...";
    }

    private void deleteRecursively(Path dir) {
        try (var paths = Files.walk(dir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.delete(p);
                } catch (IOException e) {
                    logger.warn("Failed to delete judge temp file: " + p);
                }
            });
        } catch (IOException e) {
            logger.warn("Failed to clean up judge workspace: " + dir);
        }
    }
}
