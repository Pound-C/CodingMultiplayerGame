package com.example.springbootdemo.service.impl;

import com.example.springbootdemo.domain.Match;
import com.example.springbootdemo.domain.MatchParticipant;
import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.Submission;
import com.example.springbootdemo.domain.User;
import com.example.springbootdemo.domain.enums.SubmissionStatus;
import com.example.springbootdemo.dto.request.SubmissionCreateRequest;
import com.example.springbootdemo.dto.response.SubmissionResultDto;
import com.example.springbootdemo.exception.DataNotFoundException;
import com.example.springbootdemo.exception.UnauthorizedException;
import com.example.springbootdemo.repository.MatchParticipantRepository;
import com.example.springbootdemo.repository.MatchRepository;
import com.example.springbootdemo.repository.ProblemRepository;
import com.example.springbootdemo.repository.SubmissionRepository;
import com.example.springbootdemo.repository.TestCaseRepository;
import com.example.springbootdemo.repository.UserRepository;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.JudgeService;
import com.example.springbootdemo.service.SubmissionService;
import com.example.springbootdemo.util.Logging;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Practice-mode (and match-linked) submission handling: persists the submission, then hands it off to the async judge pipeline. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubmissionServiceImpl implements SubmissionService {

    private final ILogger logger = new LoggerWrapper(getClass());

    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final MatchParticipantRepository matchParticipantRepository;
    private final TestCaseRepository testCaseRepository;
    private final JudgeService judgeService;

    @Override
    @Transactional
    public SubmissionResultDto submit(AuthenticatedUser authUser, SubmissionCreateRequest request) {
        logger.debug(Logging.logEnter(Logging.mask(authUser.username()), request.problemId(), request.language()));

        Problem problem = problemRepository
                .findById(request.problemId())
                .orElseThrow(() -> new DataNotFoundException("Problem not found: " + request.problemId()));
        User user = userRepository
                .findById(authUser.id())
                .orElseThrow(() -> new DataNotFoundException("User not found: " + Logging.mask(authUser.id())));

        Match match = null;
        MatchParticipant participant = null;
        if (request.matchId() != null) {
            match = matchRepository.findById(request.matchId()).orElse(null);
            if (match != null) {
                participant = matchParticipantRepository
                        .findByMatchIdAndUserId(match.getId(), user.getId())
                        .orElse(null);
            }
        }

        int totalTests =
                testCaseRepository.findByProblemIdOrderByOrderIndexAsc(problem.getId()).size();

        Submission submission = Submission.builder()
                .match(match)
                .participant(participant)
                .user(user)
                .problem(problem)
                .language(request.language())
                .sourceCode(request.sourceCode())
                .status(SubmissionStatus.PENDING)
                .totalTests(totalTests)
                .build();
        submission = submissionRepository.save(submission);
        Long submissionId = submission.getId();

        // Defer the async judge kick-off until this transaction actually commits, so the
        // judge thread's own query is guaranteed to see the just-inserted row.
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    judgeService.judge(submissionId);
                }
            });
        } else {
            judgeService.judge(submissionId);
        }

        SubmissionResultDto result = toDto(submission);
        logger.debug(Logging.logExit(Logging.mask(result.id()), result.status()));
        return result;
    }

    @Override
    public SubmissionResultDto getResult(AuthenticatedUser authUser, Long submissionId) {
        logger.debug(Logging.logEnter(Logging.mask(authUser.username()), Logging.mask(submissionId)));

        Submission submission = submissionRepository
                .findById(submissionId)
                .orElseThrow(() -> new DataNotFoundException("Submission not found: " + Logging.mask(submissionId)));
        if (!submission.getUser().getId().equals(authUser.id())) {
            throw new UnauthorizedException("This submission does not belong to you");
        }

        SubmissionResultDto result = toDto(submission);
        logger.debug(Logging.logExit(Logging.mask(result.id()), result.status()));
        return result;
    }

    private SubmissionResultDto toDto(Submission s) {
        return new SubmissionResultDto(
                s.getId(), s.getStatus(), s.getTotalTests(), s.getPassedTests(), s.getRuntimeMs(), s.getFailMessage());
    }
}
