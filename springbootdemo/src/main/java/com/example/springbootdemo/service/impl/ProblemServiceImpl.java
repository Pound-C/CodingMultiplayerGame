package com.example.springbootdemo.service.impl;

import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.TestCase;
import com.example.springbootdemo.domain.User;
import com.example.springbootdemo.domain.enums.ProblemStatus;
import com.example.springbootdemo.dto.request.ProblemCreateRequest;
import com.example.springbootdemo.dto.response.ProblemAdminDto;
import com.example.springbootdemo.dto.response.ProblemDetailDto;
import com.example.springbootdemo.dto.response.ProblemSummaryDto;
import com.example.springbootdemo.dto.response.TestCaseSampleDto;
import com.example.springbootdemo.exception.ConflictException;
import com.example.springbootdemo.exception.DataNotFoundException;
import com.example.springbootdemo.repository.ProblemRepository;
import com.example.springbootdemo.repository.TestCaseRepository;
import com.example.springbootdemo.repository.UserRepository;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.ProblemService;
import com.example.springbootdemo.util.Logging;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProblemServiceImpl implements ProblemService {

    private final ILogger logger = new LoggerWrapper(getClass());

    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;
    private final UserRepository userRepository;

    @Override
    public List<ProblemSummaryDto> listAll() {
        logger.debug(Logging.logEnter());

        List<ProblemSummaryDto> result = problemRepository.findByStatusOrderByIdAsc(ProblemStatus.APPROVED).stream()
                .map(p -> new ProblemSummaryDto(p.getId(), p.getSlug(), p.getTitle(), p.getDifficulty()))
                .toList();

        logger.debug(Logging.logExit(result.size() + " problems"));
        return result;
    }

    @Override
    public ProblemDetailDto getBySlug(String slug) {
        logger.debug(Logging.logEnter(slug));
        Problem problem = problemRepository
                .findBySlug(slug)
                .filter(p -> p.getStatus() == ProblemStatus.APPROVED)
                .orElseThrow(() -> new DataNotFoundException("Problem not found: " + slug));
        ProblemDetailDto result = toDetailDto(problem);
        logger.debug(Logging.logExit(result.id()));
        return result;
    }

    @Override
    public ProblemDetailDto getById(Long id) {
        logger.debug(Logging.logEnter(id));
        Problem problem = problemRepository
                .findById(id)
                .filter(p -> p.getStatus() == ProblemStatus.APPROVED)
                .orElseThrow(() -> new DataNotFoundException("Problem not found: " + id));
        ProblemDetailDto result = toDetailDto(problem);
        logger.debug(Logging.logExit(result.id()));
        return result;
    }

    private ProblemDetailDto toDetailDto(Problem problem) {
        List<TestCaseSampleDto> samples =
                testCaseRepository.findByProblemIdAndIsSampleTrueOrderByOrderIndexAsc(problem.getId()).stream()
                        .map(this::toSampleDto)
                        .toList();
        return new ProblemDetailDto(
                problem.getId(),
                problem.getSlug(),
                problem.getTitle(),
                problem.getStatementMarkdown(),
                problem.getDifficulty(),
                problem.getFunctionName(),
                problem.getParamsJson(),
                problem.getReturnType(),
                problem.getJavaStub(),
                problem.getPythonStub(),
                problem.getJsStub(),
                problem.getTimeLimitMs(),
                samples);
    }

    @Override
    @Transactional
    public ProblemSummaryDto createByAdmin(AuthenticatedUser admin, ProblemCreateRequest request) {
        Problem problem = buildProblemEntity(request, ProblemStatus.APPROVED, null);
        problem = problemRepository.save(problem);
        logger.info("Admin {} published problem '{}'", Logging.mask(admin.username()), problem.getSlug());
        return new ProblemSummaryDto(problem.getId(), problem.getSlug(), problem.getTitle(), problem.getDifficulty());
    }

    @Override
    @Transactional
    public ProblemAdminDto submitForReview(AuthenticatedUser user, ProblemCreateRequest request) {
        Problem problem = buildProblemEntity(request, ProblemStatus.PENDING, user.id());
        problem = problemRepository.save(problem);
        logger.info("User {} submitted problem '{}' for review", Logging.mask(user.username()), problem.getSlug());
        return toAdminDto(problem);
    }

    @Override
    public List<ProblemAdminDto> listPending() {
        return toAdminDtos(problemRepository.findByStatusOrderByCreatedAtAsc(ProblemStatus.PENDING));
    }

    @Override
    @Transactional
    public ProblemAdminDto approve(AuthenticatedUser admin, Long problemId) {
        Problem problem = problemRepository
                .findById(problemId)
                .orElseThrow(() -> new DataNotFoundException("Problem not found: " + problemId));
        problem.setStatus(ProblemStatus.APPROVED);
        problem.setReviewedByUserId(admin.id());
        problem.setReviewedAt(Instant.now());
        problem.setReviewNote(null);
        problem = problemRepository.save(problem);
        logger.info("Admin {} approved problem '{}'", Logging.mask(admin.username()), problem.getSlug());
        return toAdminDto(problem);
    }

    @Override
    @Transactional
    public ProblemAdminDto reject(AuthenticatedUser admin, Long problemId, String note) {
        Problem problem = problemRepository
                .findById(problemId)
                .orElseThrow(() -> new DataNotFoundException("Problem not found: " + problemId));
        problem.setStatus(ProblemStatus.REJECTED);
        problem.setReviewedByUserId(admin.id());
        problem.setReviewedAt(Instant.now());
        problem.setReviewNote(note);
        problem = problemRepository.save(problem);
        logger.info("Admin {} rejected problem '{}'", Logging.mask(admin.username()), problem.getSlug());
        return toAdminDto(problem);
    }

    private Problem buildProblemEntity(ProblemCreateRequest request, ProblemStatus status, Long submittedByUserId) {
        if (problemRepository.findBySlug(request.slug()).isPresent()) {
            throw new ConflictException("A problem with slug '" + request.slug() + "' already exists");
        }
        Problem problem = Problem.builder()
                .slug(request.slug())
                .title(request.title())
                .statementMarkdown(request.statementMarkdown())
                .difficulty(request.difficulty())
                .functionName(request.functionName())
                .paramsJson(request.paramsJson())
                .returnType(request.returnType())
                .javaStub(request.javaStub())
                .pythonStub(request.pythonStub())
                .jsStub(request.jsStub())
                .status(status)
                .submittedByUserId(submittedByUserId)
                .build();
        request.testCases().forEach(tc -> problem.getTestCases()
                .add(TestCase.builder()
                        .problem(problem)
                        .input(tc.input())
                        .expectedOutput(tc.expectedOutput())
                        .isSample(tc.isSample())
                        .orderIndex(tc.orderIndex())
                        .build()));
        return problem;
    }

    private ProblemAdminDto toAdminDto(Problem problem) {
        return toAdminDtos(List.of(problem)).get(0);
    }

    private List<ProblemAdminDto> toAdminDtos(List<Problem> problems) {
        Set<Long> submitterIds = problems.stream()
                .map(Problem::getSubmittedByUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> usernames = userRepository.findAllById(submitterIds).stream()
                .collect(Collectors.toMap(User::getId, User::getUsername));

        return problems.stream()
                .map(p -> new ProblemAdminDto(
                        p.getId(),
                        p.getSlug(),
                        p.getTitle(),
                        p.getDifficulty(),
                        p.getStatus(),
                        p.getSubmittedByUserId(),
                        p.getSubmittedByUserId() != null ? usernames.get(p.getSubmittedByUserId()) : null,
                        p.getReviewedByUserId(),
                        p.getReviewedAt(),
                        p.getReviewNote(),
                        p.getCreatedAt()))
                .toList();
    }

    private TestCaseSampleDto toSampleDto(TestCase testCase) {
        return new TestCaseSampleDto(testCase.getInput(), testCase.getExpectedOutput());
    }
}
