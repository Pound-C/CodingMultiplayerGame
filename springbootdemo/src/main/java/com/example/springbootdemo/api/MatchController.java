package com.example.springbootdemo.api;

import com.example.springbootdemo.dto.request.LobbyJoinRequest;
import com.example.springbootdemo.dto.request.SingleMatchCreateRequest;
import com.example.springbootdemo.dto.response.MatchHistoryEntryDto;
import com.example.springbootdemo.dto.response.MatchStateDto;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.DuelQueueService;
import com.example.springbootdemo.service.MatchService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final DuelQueueService duelQueueService;

    @GetMapping("/history")
    public List<MatchHistoryEntryDto> getHistory(@AuthenticationPrincipal AuthenticatedUser user) {
        return matchService.getHistory(user);
    }

    @GetMapping("/{id}")
    public MatchStateDto getMatch(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return matchService.getMatchState(id, user);
    }

    @PostMapping("/single")
    public ResponseEntity<MatchStateDto> createSingleMatch(
            @AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody SingleMatchCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(matchService.createSingleMatch(user, request.problemId()));
    }

    @PostMapping("/duel/queue")
    public ResponseEntity<Void> joinDuelQueue(@AuthenticationPrincipal AuthenticatedUser user) {
        duelQueueService.joinQueue(user);
        return ResponseEntity.accepted().build();
    }

    @DeleteMapping("/duel/queue")
    public ResponseEntity<Void> leaveDuelQueue(@AuthenticationPrincipal AuthenticatedUser user) {
        duelQueueService.leaveQueue(user.id());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/lobby")
    public ResponseEntity<MatchStateDto> createLobbyRoom(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(matchService.createLobbyRoom(user));
    }

    @PostMapping("/lobby/join")
    public MatchStateDto joinLobbyRoom(
            @AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody LobbyJoinRequest request) {
        return matchService.joinLobbyRoom(user, request.roomCode());
    }

    @PostMapping("/{id}/start")
    public MatchStateDto startLobbyMatch(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return matchService.startLobbyMatch(user, id);
    }

    @PostMapping("/{id}/leave")
    public MatchStateDto leaveLobbyRoom(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return matchService.leaveLobbyRoom(user, id);
    }
}
