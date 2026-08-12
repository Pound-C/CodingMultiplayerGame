package com.example.springbootdemo.ws;

import com.example.springbootdemo.security.AuthenticatedUser;
import com.example.springbootdemo.security.JwtService;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

/**
 * Authenticates the STOMP CONNECT frame using the same JWT the React client already holds for
 * REST calls (sent as an {@code Authorization: Bearer <token>} STOMP header), since there's no
 * shared HTTP session to piggyback on with a decoupled SPA.
 */
@Component
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final ILogger logger = new LoggerWrapper(getClass());
    private final JwtService jwtService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String header = accessor.getFirstNativeHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) {
                logger.warn("STOMP CONNECT rejected: missing Authorization header");
                throw new MessagingException("Missing Authorization header on CONNECT");
            }
            Optional<AuthenticatedUser> user = jwtService.parseToken(header.substring(7));
            if (user.isEmpty()) {
                logger.warn("STOMP CONNECT rejected: invalid or expired token");
                throw new MessagingException("Invalid or expired token");
            }
            accessor.setUser(new StompPrincipal(user.get()));
        }
        return message;
    }
}
