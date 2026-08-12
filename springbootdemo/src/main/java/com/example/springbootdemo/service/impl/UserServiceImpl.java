package com.example.springbootdemo.service.impl;

import com.example.springbootdemo.domain.MatchParticipant;
import com.example.springbootdemo.domain.User;
import com.example.springbootdemo.domain.enums.MatchMode;
import com.example.springbootdemo.domain.enums.MatchStatus;
import com.example.springbootdemo.domain.enums.ParticipantStatus;
import com.example.springbootdemo.dto.response.LeaderboardEntryDto;
import com.example.springbootdemo.dto.response.ProfileStatsDto;
import com.example.springbootdemo.exception.DataNotFoundException;
import com.example.springbootdemo.repository.MatchParticipantRepository;
import com.example.springbootdemo.repository.UserRepository;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.UserService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Set<MatchMode> COMPETITIVE_MODES = Set.of(MatchMode.DUEL, MatchMode.LOBBY);

    private final UserRepository userRepository;
    private final MatchParticipantRepository matchParticipantRepository;

    @Override
    public List<LeaderboardEntryDto> getLeaderboard() {
        List<User> top = userRepository.findTop50ByOrderByRatingDesc();
        List<LeaderboardEntryDto> entries = new ArrayList<>();
        for (int i = 0; i < top.size(); i++) {
            User u = top.get(i);
            entries.add(new LeaderboardEntryDto(i + 1, u.getId(), u.getUsername(), u.getRating()));
        }
        return entries;
    }

    @Override
    public ProfileStatsDto getProfile(AuthenticatedUser authUser) {
        User user = userRepository
                .findById(authUser.id())
                .orElseThrow(() -> new DataNotFoundException("User not found: " + authUser.id()));

        List<MatchParticipant> participations =
                matchParticipantRepository.findByUserIdWithMatchOrderByJoinedAtDesc(user.getId());

        List<MatchParticipant> finishedCompetitive = participations.stream()
                .filter(p -> p.getMatch().getStatus() == MatchStatus.FINISHED)
                .filter(p -> COMPETITIVE_MODES.contains(p.getMatch().getMode()))
                .toList();

        long matchesPlayed = finishedCompetitive.size();
        long wins = finishedCompetitive.stream()
                .filter(p -> p.getRank() != null && p.getRank() == 1)
                .count();
        double winRate = matchesPlayed == 0 ? 0.0 : (double) wins / matchesPlayed;

        long problemsSolved = participations.stream()
                .filter(p -> p.getStatus() == ParticipantStatus.SOLVED)
                .map(p -> p.getMatch().getProblem() != null ? p.getMatch().getProblem().getId() : null)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet())
                .size();

        long leaderboardRank = userRepository.countByRatingGreaterThan(user.getRating()) + 1;

        return new ProfileStatsDto(
                user.getId(),
                user.getUsername(),
                user.getRating(),
                leaderboardRank,
                matchesPlayed,
                wins,
                winRate,
                problemsSolved);
    }
}
