package com.example.springbootdemo.ws;

import com.example.springbootdemo.security.AuthenticatedUser;
import java.security.Principal;

/** Wraps the JWT-derived {@link AuthenticatedUser} as the STOMP session's Principal. */
public class StompPrincipal implements Principal {

    private final AuthenticatedUser user;

    public StompPrincipal(AuthenticatedUser user) {
        this.user = user;
    }

    @Override
    public String getName() {
        // Must be unique per user: this is the key convertAndSendToUser(...) routes on.
        return user.username();
    }

    public AuthenticatedUser user() {
        return user;
    }
}
