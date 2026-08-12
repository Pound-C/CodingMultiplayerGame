package com.example.springbootdemo.service.impl;

import com.example.springbootdemo.config.GameProperties;
import com.example.springbootdemo.domain.User;
import com.example.springbootdemo.dto.response.MatchStateDto;
import com.example.springbootdemo.exception.DataNotFoundException;
import com.example.springbootdemo.repository.UserRepository;
import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.service.DuelQueueService;
import com.example.springbootdemo.service.MatchService;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import com.example.springbootdemo.ws.WsBroadcaster;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * In-memory 1v1 matchmaking queue (single-instance app, no need for a distributed queue). A
 * scheduled sweep pairs the two longest-waiting players once their rating gap is close enough,
 * widening the allowed gap the longer they wait so nobody waits forever.
 */
@Service
@RequiredArgsConstructor
public class DuelQueueServiceImpl implements DuelQueueService {

    private static final int RATING_GAP_GROWTH_PER_SECOND = 20;

    private final ILogger logger = new LoggerWrapper(getClass());

    private final UserRepository userRepository;
    private final MatchService matchService;
    private final WsBroadcaster wsBroadcaster;
    private final GameProperties gameProperties;

    private final Map<Long, QueueEntry> queue = new ConcurrentHashMap<>();

    private record QueueEntry(Long userId, String username, int rating, Instant queuedAt) {}

    @Override
    public void joinQueue(AuthenticatedUser user) {
        User entity = userRepository
                .findById(user.id())
                .orElseThrow(() -> new DataNotFoundException("User not found"));
        queue.put(user.id(), new QueueEntry(user.id(), user.username(), entity.getRating(), Instant.now()));
        logger.info("User joined duel queue: {}", user.username());
    }

    @Override
    public void leaveQueue(Long userId) {
        queue.remove(userId);
    }

    @Scheduled(fixedDelay = 1000)
    public void tryMatchPlayers() {
        if (queue.size() < 2) {
            return;
        }
        List<QueueEntry> waiting = new ArrayList<>(queue.values());
        waiting.sort(Comparator.comparing(QueueEntry::queuedAt));
        Set<Long> matched = new HashSet<>();
        Instant now = Instant.now();

        for (int i = 0; i < waiting.size(); i++) {
            QueueEntry a = waiting.get(i);
            if (matched.contains(a.userId())) {
                continue;
            }
            for (int j = i + 1; j < waiting.size(); j++) {
                QueueEntry b = waiting.get(j);
                if (matched.contains(b.userId())) {
                    continue;
                }
                long waitedSeconds = Duration.between(a.queuedAt(), now).getSeconds();
                int allowedGap = gameProperties.getDuelMinRatingGap() + (int) (waitedSeconds * RATING_GAP_GROWTH_PER_SECOND);
                if (Math.abs(a.rating() - b.rating()) <= allowedGap) {
                    matched.add(a.userId());
                    matched.add(b.userId());
                    queue.remove(a.userId());
                    queue.remove(b.userId());
                    pair(a, b);
                    break;
                }
            }
        }
    }

    private void pair(QueueEntry a, QueueEntry b) {
        try {
            MatchStateDto state = matchService.createDuelMatch(a.userId(), b.userId());
            wsBroadcaster.toUser(a.username(), "/queue/match-found", state);
            wsBroadcaster.toUser(b.username(), "/queue/match-found", state);
            logger.info("Paired duel: {} vs {} -> match {}", a.username(), b.username(), state.id());
        } catch (RuntimeException e) {
            logger.error("Failed to create duel match for " + a.username() + " vs " + b.username(), e);
            queue.putIfAbsent(a.userId(), a);
            queue.putIfAbsent(b.userId(), b);
        }
    }
}
