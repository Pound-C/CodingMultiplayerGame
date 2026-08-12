package com.example.springbootdemo.service;

import com.example.springbootdemo.domain.Submission;
import com.example.springbootdemo.dto.response.MatchHistoryEntryDto;
import com.example.springbootdemo.dto.response.MatchStateDto;
import com.example.springbootdemo.security.AuthenticatedUser;
import java.util.List;

public interface MatchService {

    MatchStateDto getMatchState(Long matchId, AuthenticatedUser requester);

    List<MatchHistoryEntryDto> getHistory(AuthenticatedUser user);

    /** Instant 1-participant timed challenge on a chosen problem: no matchmaking, no rating change. */
    MatchStateDto createSingleMatch(AuthenticatedUser user, Long problemId);

    /** Pairs two queued players onto a random problem and starts the clock. */
    MatchStateDto createDuelMatch(Long userIdA, Long userIdB);

    /** Creates a WAITING lobby room with a shareable code; creator is the host and first participant. */
    MatchStateDto createLobbyRoom(AuthenticatedUser host);

    /** Joins an existing WAITING lobby room by its code. */
    MatchStateDto joinLobbyRoom(AuthenticatedUser user, String roomCode);

    /** Host-only: picks a random problem and starts the clock once enough players have joined. */
    MatchStateDto startLobbyMatch(AuthenticatedUser host, Long matchId);

    /** Leaves a lobby room before it starts; hands off host if the host leaves, cancels if empty. */
    MatchStateDto leaveLobbyRoom(AuthenticatedUser user, Long matchId);

    /** Called by the judge pipeline after every graded submission tied to a match. */
    void onSubmissionGraded(Submission submission);

    /** Scheduled sweep: ends any match whose clock ran out with nobody having solved it. */
    void endExpiredMatches();
}
