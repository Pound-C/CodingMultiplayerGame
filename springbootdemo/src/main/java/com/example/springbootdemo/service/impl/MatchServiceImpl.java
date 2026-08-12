package com.example.springbootdemo.service.impl;

import com.example.springbootdemo.config.GameProperties;
import com.example.springbootdemo.domain.Match;
import com.example.springbootdemo.domain.MatchParticipant;
import com.example.springbootdemo.domain.Problem;
import com.example.springbootdemo.domain.Submission;
import com.example.springbootdemo.domain.User;
import com.example.springbootdemo.domain.enums.MatchMode;
import com.example.springbootdemo.domain.enums.MatchStatus;
import com.example.springbootdemo.domain.enums.ParticipantStatus;
import com.example.springbootdemo.domain.enums.SubmissionStatus;
import com.example.springbootdemo.dto.response.MatchHistoryEntryDto;
import com.example.springbootdemo.dto.response.MatchParticipantDto;
import com.example.springbootdemo.dto.response.MatchStateDto;
import com.example.springbootdemo.exception.DataNotFoundException;
import com.example.springbootdemo.exception.UnauthorizedException;
import com.example.springbootdemo.repository.MatchParticipantRepository;
import com.example.springbootdemo.repository.MatchRepository;
import com.example.springbootdemo.repository.ProblemRepository;
import com.example.springbootdemo.repository.UserRepository;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.MatchService;
import com.example.springbootdemo.service.RatingService;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import com.example.springbootdemo.ws.WsBroadcaster;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final ILogger logger = new LoggerWrapper(getClass());

    private final MatchRepository matchRepository;
    private final MatchParticipantRepository matchParticipantRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final RatingService ratingService;
    private final WsBroadcaster wsBroadcaster;
    private final GameProperties gameProperties;

    @Override
    @Transactional(readOnly = true)
    public MatchStateDto getMatchState(Long matchId, AuthenticatedUser requester) {
        Match match = matchRepository
                .findByIdWithDetails(matchId)
                .orElseThrow(() -> new DataNotFoundException("Match not found: " + matchId));
        boolean isParticipant = match.getParticipants().stream()
                .anyMatch(p -> p.getUser().getId().equals(requester.id()));
        if (!isParticipant) {
            throw new UnauthorizedException("You are not a participant in this match");
        }
        return toDto(match);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MatchHistoryEntryDto> getHistory(AuthenticatedUser user) {
        return matchParticipantRepository.findByUserIdWithMatchOrderByJoinedAtDesc(user.id()).stream()
                .map(p -> new MatchHistoryEntryDto(
                        p.getMatch().getId(),
                        p.getMatch().getMode(),
                        p.getMatch().getProblem() != null ? p.getMatch().getProblem().getTitle() : null,
                        p.getRatingBefore(),
                        p.getRatingAfter(),
                        p.getRank(),
                        p.getJoinedAt() != null ? p.getJoinedAt().toEpochMilli() : null))
                .toList();
    }

    @Override
    @Transactional
    public MatchStateDto createSingleMatch(AuthenticatedUser authUser, Long problemId) {
        User user = userRepository
                .findById(authUser.id())
                .orElseThrow(() -> new DataNotFoundException("User not found"));
        Problem problem = problemRepository
                .findById(problemId)
                .orElseThrow(() -> new DataNotFoundException("Problem not found: " + problemId));

        Match match = matchRepository.save(Match.builder()
                .mode(MatchMode.SINGLE)
                .status(MatchStatus.IN_PROGRESS)
                .problem(problem)
                .durationSeconds(gameProperties.getMatchDurationSeconds())
                .startedAt(Instant.now())
                .build());

        MatchParticipant participant = matchParticipantRepository.save(MatchParticipant.builder()
                .match(match)
                .user(user)
                .ratingBefore(user.getRating())
                .status(ParticipantStatus.JOINED)
                .build());
        // Build the DTO from these in-memory objects rather than re-querying: a fetch-join
        // re-query for this same id, in this same persistence context, won't refresh the
        // already-initialized (empty) participants list on the just-created `match` instance.
        match.getParticipants().add(participant);

        logger.info("Created single-player match id={} for problem={}", match.getId(), problem.getSlug());
        return toDto(match);
    }

    @Override
    @Transactional
    public MatchStateDto createDuelMatch(Long userIdA, Long userIdB) {
        User userA = userRepository.findById(userIdA).orElseThrow(() -> new DataNotFoundException("User not found"));
        User userB = userRepository.findById(userIdB).orElseThrow(() -> new DataNotFoundException("User not found"));

        List<Problem> problems = problemRepository.findAllByOrderByIdAsc();
        Problem problem = problems.get(ThreadLocalRandom.current().nextInt(problems.size()));

        Match match = matchRepository.save(Match.builder()
                .mode(MatchMode.DUEL)
                .status(MatchStatus.IN_PROGRESS)
                .problem(problem)
                .durationSeconds(gameProperties.getMatchDurationSeconds())
                .startedAt(Instant.now())
                .build());

        MatchParticipant participantA = matchParticipantRepository.save(MatchParticipant.builder()
                .match(match)
                .user(userA)
                .ratingBefore(userA.getRating())
                .status(ParticipantStatus.JOINED)
                .build());
        MatchParticipant participantB = matchParticipantRepository.save(MatchParticipant.builder()
                .match(match)
                .user(userB)
                .ratingBefore(userB.getRating())
                .status(ParticipantStatus.JOINED)
                .build());
        // See createSingleMatch: build from the in-memory graph, not a same-transaction re-query.
        match.getParticipants().add(participantA);
        match.getParticipants().add(participantB);

        logger.info("Created duel match id={} for problem={}", match.getId(), problem.getSlug());
        return toDto(match);
    }

    @Override
    @Transactional
    public void onSubmissionGraded(Submission submission) {
        if (submission.getMatch() == null || submission.getParticipant() == null) {
            return;
        }
        Match match = matchRepository.findByIdWithDetails(submission.getMatch().getId()).orElse(null);
        if (match == null) {
            return;
        }

        if (submission.getStatus() == SubmissionStatus.ACCEPTED && match.getStatus() == MatchStatus.IN_PROGRESS) {
            Long participantId = submission.getParticipant().getId();
            MatchParticipant winner = match.getParticipants().stream()
                    .filter(p -> p.getId().equals(participantId))
                    .findFirst()
                    .orElse(null);
            if (winner != null) {
                switch (match.getMode()) {
                    case SINGLE -> endSingleAsWin(match, winner);
                    case DUEL -> endDuelAsWin(match, winner);
                    case LOBBY -> broadcast(match); // lobby scoring lands in a later phase
                }
                return;
            }
        }

        broadcast(match);
    }

    @Override
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void endExpiredMatches() {
        List<Match> inProgress =
                matchRepository.findByStatusAndModeIn(MatchStatus.IN_PROGRESS, List.of(MatchMode.SINGLE, MatchMode.DUEL));
        Instant now = Instant.now();

        for (Match candidate : inProgress) {
            if (candidate.getStartedAt() == null
                    || now.isBefore(candidate.getStartedAt().plusSeconds(candidate.getDurationSeconds()))) {
                continue;
            }
            Match match = matchRepository.findByIdWithDetails(candidate.getId()).orElse(null);
            if (match == null || match.getStatus() != MatchStatus.IN_PROGRESS) {
                continue;
            }

            match.getParticipants().forEach(p -> {
                if (p.getStatus() != ParticipantStatus.SOLVED) {
                    p.setStatus(ParticipantStatus.DNF);
                }
            });
            match.setStatus(MatchStatus.FINISHED);
            match.setEndedAt(now);
            matchParticipantRepository.saveAll(match.getParticipants());
            matchRepository.save(match);
            logger.info("Match expired with no winner: id={}", match.getId());
            broadcast(match);
        }
    }

    private void endSingleAsWin(Match match, MatchParticipant winner) {
        winner.setRank(1);
        match.setStatus(MatchStatus.FINISHED);
        match.setEndedAt(Instant.now());
        matchParticipantRepository.save(winner);
        matchRepository.save(match);
        broadcast(match);
    }

    private void endDuelAsWin(Match match, MatchParticipant winner) {
        MatchParticipant loser = match.getParticipants().stream()
                .filter(p -> !p.getId().equals(winner.getId()))
                .findFirst()
                .orElse(null);

        winner.setRank(1);
        if (loser != null) {
            RatingService.EloResult elo =
                    ratingService.computeDuel(winner.getUser().getRating(), loser.getUser().getRating());
            winner.setRatingAfter(elo.newWinnerRating());
            loser.setRatingAfter(elo.newLoserRating());
            loser.setRank(2);
            winner.getUser().setRating(elo.newWinnerRating());
            loser.getUser().setRating(elo.newLoserRating());
            userRepository.save(winner.getUser());
            userRepository.save(loser.getUser());
            matchParticipantRepository.save(loser);
        }

        match.setStatus(MatchStatus.FINISHED);
        match.setEndedAt(Instant.now());
        matchParticipantRepository.save(winner);
        matchRepository.save(match);
        broadcast(match);
    }

    private void broadcast(Match match) {
        wsBroadcaster.toTopic("/topic/match." + match.getId(), toDto(match));
    }

    private MatchStateDto toDto(Match match) {
        List<MatchParticipantDto> participants = match.getParticipants().stream()
                .sorted(Comparator.comparing(MatchParticipant::getJoinedAt))
                .map(p -> new MatchParticipantDto(
                        p.getUser().getId(),
                        p.getUser().getUsername(),
                        p.getRatingAfter() != null ? p.getRatingAfter() : p.getUser().getRating(),
                        p.getStatus(),
                        p.getFinishTimeMs(),
                        p.getRank()))
                .toList();
        return new MatchStateDto(
                match.getId(),
                match.getMode(),
                match.getStatus(),
                match.getRoomCode(),
                match.getProblem() != null ? match.getProblem().getId() : null,
                match.getProblem() != null ? match.getProblem().getTitle() : null,
                match.getDurationSeconds(),
                match.getStartedAt() != null ? match.getStartedAt().toEpochMilli() : null,
                participants);
    }
}
