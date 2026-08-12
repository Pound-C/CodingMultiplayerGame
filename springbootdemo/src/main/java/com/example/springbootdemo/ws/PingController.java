package com.example.springbootdemo.ws;

import java.time.Instant;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

/** Minimal round-trip check for the STOMP pipeline: connect, auth, send, per-user reply. */
@Controller
public class PingController {

    @MessageMapping("/ping")
    @SendToUser("/queue/pong")
    public String ping(StompPrincipal principal) {
        return "pong for " + principal.user().username() + " at " + Instant.now();
    }
}
