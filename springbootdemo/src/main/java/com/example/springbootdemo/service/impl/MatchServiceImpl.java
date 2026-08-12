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
import com.example.springbootdemo.domain.enums.ProblemStatus;
import com.example.springbootdemo.domain.enums.SubmissionStatus;
import com.example.springbootdemo.dto.response.MatchHistoryEntryDto;
import com.example.springbootdemo.dto.response.MatchParticipantDto;
import com.example.springbootdemo.dto.response.MatchStateDto;
import com.example.springbootdemo.exception.ConflictException;
import com.example.springbootdemo.exception.DataNotFoundException;
import com.example.springbootdemo.exception.UnauthorizedException;
import com.example.springbootdemo.repository.MatchParticipantRepository;
import com.example.springbootdemo.repository.MatchRepository;
import com.example.springbootdemo.repository.ProblemRepository;
import com.example.springbootdemo.repository.SubmissionRepository;
import com.example.springbootdemo.repository.UserRepository;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.MatchService;
import com.example.springbootdemo.service.RatingService;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import com.example.springbootdemo.ws.WsBroadcaster;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private static final int LOBBY_MIN_PLAYERS = 2;
    private static final int LOBBY_MAX_PLAYERS = 8;
    private static final String ROOM_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // no O/0/I/1

    private final ILogger logger = new LoggerWrapper(getClass());

    private final MatchRepository matchRepository;
    private final MatchParticipantRepository matchParticipantRepository;
    private final ProblemRepository problemRepository;
    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final RatingService ratingService;
    private final WsBroadcaster wsBroadcaster;
    private final GameProperties gameProperties;

    /**
     * A participant's best-so-far submission in a match: highest pass ratio, earliest to reach it.
     * {@code attempted} is true as soon as the participant has any submission row at all, even one
     * still being judged asynchronously — this is what separates "submitted but not graded yet"
     * (ranked worst-case, not DNF) from a true DNF (never submitted anything).
     */
    private record BestSubmission(Integer passed, Integer total, Instant achievedAt, boolean attempted) {
        static BestSubmission none() {
            return new BestSubmission(null, null, null, false);
        }

        double ratio() {
            return total == null || total == 0 ? 0.0 : (double) passed / total;
        }
    }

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
                .filter(p -> p.getStatus() == ProblemStatus.APPROVED)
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

        Problem problem = randomApprovedProblem();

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
    public MatchStateDto createLobbyRoom(AuthenticatedUser authUser) {
        User host = userRepository
                .findById(authUser.id())
                .orElseThrow(() -> new DataNotFoundException("User not found"));
        String roomCode = generateUniqueRoomCode();

        Match match = matchRepository.save(Match.builder()
                .mode(MatchMode.LOBBY)
                .status(MatchStatus.WAITING)
                .roomCode(roomCode)
                .hostUserId(host.getId())
                .durationSeconds(gameProperties.getMatchDurationSeconds())
                .build());

        MatchParticipant participant = matchParticipantRepository.save(MatchParticipant.builder()
                .match(match)
                .user(host)
                .ratingBefore(host.getRating())
                .status(ParticipantStatus.JOINED)
                .build());
        match.getParticipants().add(participant);

        logger.info("Created lobby room code={} host={}", roomCode, host.getUsername());
        return toDto(match);
    }

    @Override
    @Transactional
    public MatchStateDto joinLobbyRoom(AuthenticatedUser authUser, String roomCode) {
        User user = userRepository
                .findById(authUser.id())
                .orElseThrow(() -> new DataNotFoundException("User not found"));
        Match found = matchRepository
                .findByRoomCode(roomCode.toUpperCase())
                .orElseThrow(() -> new DataNotFoundException("No lobby room with code " + roomCode));
        Match match = matchRepository.findByIdWithDetails(found.getId()).orElseThrow();

        if (match.getStatus() != MatchStatus.WAITING) {
            throw new ConflictException("This lobby has already started or ended");
        }
        boolean alreadyJoined =
                match.getParticipants().stream().anyMatch(p -> p.getUser().getId().equals(user.getId()));
        if (!alreadyJoined) {
            if (match.getParticipants().size() >= LOBBY_MAX_PLAYERS) {
                throw new ConflictException("This lobby room is full");
            }
            MatchParticipant participant = matchParticipantRepository.save(MatchParticipant.builder()
                    .match(match)
                    .user(user)
                    .ratingBefore(user.getRating())
                    .status(ParticipantStatus.JOINED)
                    .build());
            match.getParticipants().add(participant);
            logger.info("User {} joined lobby room {}", user.getUsername(), roomCode);
        }
        return broadcast(match);
    }

    @Override
    @Transactional
    public MatchStateDto startLobbyMatch(AuthenticatedUser authUser, Long matchId) {
        Match match = matchRepository
                .findByIdWithDetails(matchId)
                .orElseThrow(() -> new DataNotFoundException("Match not found: " + matchId));
        if (!authUser.id().equals(match.getHostUserId())) {
            throw new UnauthorizedException("Only the host can start this lobby");
        }
        if (match.getStatus() != MatchStatus.WAITING) {
            throw new ConflictException("This lobby has already started or ended");
        }
        if (match.getParticipants().size() < LOBBY_MIN_PLAYERS) {
            throw new ConflictException("Need at least " + LOBBY_MIN_PLAYERS + " players to start");
        }

        Problem problem = randomApprovedProblem();
        match.setProblem(problem);
        match.setStatus(MatchStatus.IN_PROGRESS);
        match.setStartedAt(Instant.now());
        matchRepository.save(match);

        logger.info(
                "Lobby room {} started with {} players on problem {}",
                match.getRoomCode(),
                match.getParticipants().size(),
                problem.getSlug());
        return broadcast(match);
    }

    @Override
    @Transactional
    public MatchStateDto leaveLobbyRoom(AuthenticatedUser authUser, Long matchId) {
        Match match = matchRepository
                .findByIdWithDetails(matchId)
                .orElseThrow(() -> new DataNotFoundException("Match not found: " + matchId));
        if (match.getStatus() != MatchStatus.WAITING) {
            throw new ConflictException("Can't leave a lobby that has already started");
        }
        MatchParticipant leaving = match.getParticipants().stream()
                .filter(p -> p.getUser().getId().equals(authUser.id()))
                .findFirst()
                .orElseThrow(() -> new DataNotFoundException("You are not in this lobby"));

        match.getParticipants().remove(leaving);
        matchParticipantRepository.delete(leaving);

        if (match.getParticipants().isEmpty()) {
            match.setStatus(MatchStatus.CANCELLED);
            match.setEndedAt(Instant.now());
        } else if (authUser.id().equals(match.getHostUserId())) {
            MatchParticipant newHost = match.getParticipants().stream()
                    .min(Comparator.comparing(MatchParticipant::getJoinedAt))
                    .orElseThrow();
            match.setHostUserId(newHost.getUser().getId());
        }
        matchRepository.save(match);

        logger.info("User {} left lobby room {}", authUser.username(), match.getRoomCode());
        return broadcast(match);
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

        // SINGLE/DUEL: a full solve ends the match immediately. LOBBY is different — with 3+
        // players racing, the first solve shouldn't cut everyone else off; the solver just keeps
        // their SOLVED status (set below in JudgeServiceImpl) and the match keeps running until
        // the timer expires or every participant has submitted (checked further down).
        if (submission.getStatus() == SubmissionStatus.ACCEPTED && match.getStatus() == MatchStatus.IN_PROGRESS) {
            Long participantId = submission.getParticipant().getId();
            MatchParticipant winner = match.getParticipants().stream()
                    .filter(p -> p.getId().equals(participantId))
                    .findFirst()
                    .orElse(null);
            if (winner != null) {
                if (match.getMode() == MatchMode.SINGLE) {
                    endSingleAsWin(match, winner);
                    return;
                }
                if (match.getMode() == MatchMode.DUEL) {
                    endDuelAsWin(match, winner);
                    return;
                }
            }
        }

        // Nobody solved it outright, but once every DUEL/LOBBY participant has submitted at least
        // once, there's no reason to keep the clock running — resolve now by best effort (same
        // percentage-then-speed ranking used at timeout) instead of waiting it out. SINGLE mode is
        // excluded: a solo player's one wrong attempt shouldn't end their whole session early.
        if (match.getStatus() == MatchStatus.IN_PROGRESS
                && (match.getMode() == MatchMode.DUEL || match.getMode() == MatchMode.LOBBY)) {
            boolean allSubmitted = match.getParticipants().size() >= 2
                    && match.getParticipants().stream()
                            .allMatch(p -> p.getStatus() == ParticipantStatus.SOLVED
                                    || p.getStatus() == ParticipantStatus.SUBMITTED);
            if (allSubmitted) {
                endByBestEffort(match, Instant.now());
                return;
            }
        }

        broadcast(match);
    }

    @Override
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void endExpiredMatches() {
        List<Match> inProgress = matchRepository.findByStatusAndModeIn(
                MatchStatus.IN_PROGRESS, List.of(MatchMode.SINGLE, MatchMode.DUEL, MatchMode.LOBBY));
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
            endByBestEffort(match, now);
        }
    }

    /**
     * Ranks the given participants by best-submission test-pass percentage (highest first),
     * breaking ties by who reached that percentage first. Participants with no judged submission
     * become DNF with no rank. Assigns sequential ranks starting at {@code startRank} to the rest
     * and returns just that ranked (submitted) subset, best to worst.
     */
    private List<MatchParticipant> rankByBestEffort(List<MatchParticipant> participants, int startRank) {
        Map<Long, BestSubmission> scores = new HashMap<>();
        for (MatchParticipant p : participants) {
            scores.put(p.getId(), bestSubmissionFor(p.getId()));
        }
        List<MatchParticipant> ranked = new ArrayList<>();
        for (MatchParticipant p : participants) {
            BestSubmission best = scores.get(p.getId());
            if (best.attempted()) {
                ranked.add(p);
                if (p.getStatus() != ParticipantStatus.SOLVED) {
                    p.setStatus(ParticipantStatus.SUBMITTED);
                }
            } else {
                p.setStatus(ParticipantStatus.DNF);
                p.setRank(null);
            }
        }
        ranked.sort(Comparator
                .comparingDouble((MatchParticipant p) -> scores.get(p.getId()).ratio())
                .reversed()
                .thenComparing(p -> scores.get(p.getId()).achievedAt()));
        for (int i = 0; i < ranked.size(); i++) {
            ranked.get(i).setRank(startRank + i);
        }
        return ranked;
    }

    /**
     * Time's up (or everyone has submitted) and the match ends on ranking rather than a single
     * clear win: rank whoever submitted something by test-pass percentage, speed as tiebreak. Elo
     * applies at half the normal K-factor here — winning "on points" should move rating less than
     * an actual solve — pairwise across everyone for a LOBBY.
     */
    private void endByBestEffort(Match match, Instant now) {
        List<MatchParticipant> submitters = rankByBestEffort(match.getParticipants(), 1);

        if (match.getMode() == MatchMode.DUEL && !submitters.isEmpty()) {
            MatchParticipant winner = submitters.get(0);
            MatchParticipant loser = submitters.size() >= 2
                    ? submitters.get(1)
                    : match.getParticipants().stream()
                            .filter(p -> !p.getId().equals(winner.getId()))
                            .findFirst()
                            .orElse(null);
            if (loser != null) {
                applyPairwiseElo(winner, loser, loser.getRank() == null ? 2 : loser.getRank());
            }
        } else if (match.getMode() == MatchMode.LOBBY) {
            // Every participant is ranked, not just the ones who submitted something — a player
            // who never attempted the problem is still last place and still takes the Elo hit,
            // same as a real "6th place" finish. Tiebreak among true no-shows by join order.
            Set<Long> submittedIds = submitters.stream().map(MatchParticipant::getId).collect(Collectors.toSet());
            List<MatchParticipant> neverSubmitted = match.getParticipants().stream()
                    .filter(p -> !submittedIds.contains(p.getId()))
                    .sorted(Comparator.comparing(MatchParticipant::getJoinedAt))
                    .toList();
            List<MatchParticipant> fullRanking = new ArrayList<>(submitters);
            int rank = submitters.size() + 1;
            for (MatchParticipant p : neverSubmitted) {
                p.setRank(rank++);
                fullRanking.add(p);
            }
            applyLobbyPairwiseElo(fullRanking);
        }

        match.setStatus(MatchStatus.FINISHED);
        match.setEndedAt(now);
        matchParticipantRepository.saveAll(match.getParticipants());
        matchRepository.save(match);
        logger.info("Match resolved by best effort at time limit: id={}", match.getId());
        broadcast(match);
    }

    private BestSubmission bestSubmissionFor(Long participantId) {
        List<Submission> submissions = submissionRepository.findByParticipantIdOrderBySubmittedAtDesc(participantId);
        if (submissions.isEmpty()) {
            return BestSubmission.none();
        }
        // Earliest submission's timestamp (list is DESC), used as a tiebreak stand-in if nothing
        // has finished grading yet — keeps this participant ranked (worst-case, 0 ratio) rather
        // than misclassified as DNF just because the async judge hasn't caught up.
        Instant earliestSubmittedAt = submissions.get(submissions.size() - 1).getSubmittedAt();
        BestSubmission best = new BestSubmission(null, null, earliestSubmittedAt, true);
        for (Submission s : submissions) {
            if (s.getTotalTests() == null || s.getPassedTests() == null) {
                continue; // not judged yet
            }
            double ratio = s.getTotalTests() == 0 ? 0.0 : (double) s.getPassedTests() / s.getTotalTests();
            boolean better = best.total() == null
                    || ratio > best.ratio()
                    || (ratio == best.ratio() && s.getSubmittedAt().isBefore(best.achievedAt()));
            if (better) {
                best = new BestSubmission(s.getPassedTests(), s.getTotalTests(), s.getSubmittedAt(), true);
            }
        }
        return best;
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

    /** Reduced-stakes (K=16) pairwise Elo update between two participants, `loserRank` recorded for context only. */
    private void applyPairwiseElo(MatchParticipant winner, MatchParticipant loser, int loserRank) {
        RatingService.EloResult elo =
                ratingService.computePartialDuel(winner.getUser().getRating(), loser.getUser().getRating());
        winner.setRatingAfter(elo.newWinnerRating());
        loser.setRatingAfter(elo.newLoserRating());
        if (loser.getRank() == null) {
            loser.setRank(loserRank);
        }
        winner.getUser().setRating(elo.newWinnerRating());
        loser.getUser().setRating(elo.newLoserRating());
        userRepository.save(winner.getUser());
        userRepository.save(loser.getUser());
    }

    /**
     * Multiplayer Elo for a LOBBY: every pair of ranked participants is treated as its own
     * reduced-stakes (K=16) 1v1, and each player's final delta is the average across every pair
     * they're part of — a standard simplified approach for round-robin-style rating updates.
     */
    private void applyLobbyPairwiseElo(List<MatchParticipant> rankedBestToWorst) {
        if (rankedBestToWorst.size() < 2) {
            return;
        }
        Map<Long, Integer> deltaSum = new HashMap<>();
        Map<Long, Integer> pairCount = new HashMap<>();
        for (int i = 0; i < rankedBestToWorst.size(); i++) {
            for (int j = i + 1; j < rankedBestToWorst.size(); j++) {
                MatchParticipant better = rankedBestToWorst.get(i);
                MatchParticipant worse = rankedBestToWorst.get(j);
                RatingService.EloResult elo = ratingService.computePartialDuel(
                        better.getUser().getRating(), worse.getUser().getRating());
                deltaSum.merge(better.getId(), elo.newWinnerRating() - better.getUser().getRating(), Integer::sum);
                pairCount.merge(better.getId(), 1, Integer::sum);
                deltaSum.merge(worse.getId(), elo.newLoserRating() - worse.getUser().getRating(), Integer::sum);
                pairCount.merge(worse.getId(), 1, Integer::sum);
            }
        }
        for (MatchParticipant p : rankedBestToWorst) {
            int totalDelta = deltaSum.getOrDefault(p.getId(), 0);
            int count = pairCount.getOrDefault(p.getId(), 1);
            int avgDelta = Math.round((float) totalDelta / count);
            int newRating = p.getUser().getRating() + avgDelta;
            p.setRatingAfter(newRating);
            p.getUser().setRating(newRating);
            userRepository.save(p.getUser());
        }
    }

    private Problem randomApprovedProblem() {
        List<Problem> problems = problemRepository.findByStatusOrderByIdAsc(ProblemStatus.APPROVED);
        if (problems.isEmpty()) {
            throw new DataNotFoundException("No approved problems available");
        }
        return problems.get(ThreadLocalRandom.current().nextInt(problems.size()));
    }

    private String generateUniqueRoomCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                sb.append(ROOM_CODE_CHARS.charAt(ThreadLocalRandom.current().nextInt(ROOM_CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (matchRepository.existsByRoomCode(code));
        return code;
    }

    private MatchStateDto broadcast(Match match) {
        MatchStateDto dto = toDto(match);
        wsBroadcaster.toTopic("/topic/match." + match.getId(), dto);
        return dto;
    }

    private MatchStateDto toDto(Match match) {
        List<MatchParticipantDto> participants = match.getParticipants().stream()
                .sorted(Comparator.comparing(MatchParticipant::getJoinedAt))
                .map(p -> {
                    BestSubmission best = bestSubmissionFor(p.getId());
                    return new MatchParticipantDto(
                            p.getUser().getId(),
                            p.getUser().getUsername(),
                            p.getRatingAfter() != null ? p.getRatingAfter() : p.getUser().getRating(),
                            p.getStatus(),
                            p.getFinishTimeMs(),
                            p.getRank(),
                            best.passed(),
                            best.total());
                })
                .toList();
        return new MatchStateDto(
                match.getId(),
                match.getMode(),
                match.getStatus(),
                match.getRoomCode(),
                match.getHostUserId(),
                match.getProblem() != null ? match.getProblem().getId() : null,
                match.getProblem() != null ? match.getProblem().getTitle() : null,
                match.getDurationSeconds(),
                match.getStartedAt() != null ? match.getStartedAt().toEpochMilli() : null,
                participants);
    }
}
