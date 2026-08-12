package com.example.springbootdemo.ws;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/** Thin wrapper over {@link SimpMessagingTemplate} used by match/lobby services to push live updates. */
@Component
@RequiredArgsConstructor
public class WsBroadcaster {

    private final SimpMessagingTemplate messagingTemplate;

    /** Broadcasts to everyone subscribed to a /topic destination, e.g. "/topic/match.42". */
    public void toTopic(String topic, Object payload) {
        messagingTemplate.convertAndSend(topic, payload);
    }

    /** Sends to one user's /user/{username}/{destination}, e.g. destination "/queue/match-found". */
    public void toUser(String username, String destination, Object payload) {
        messagingTemplate.convertAndSendToUser(username, destination, payload);
    }
}
