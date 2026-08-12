package com.example.springbootdemo.service.impl;

import com.example.springbootdemo.domain.User;
import com.example.springbootdemo.dto.request.LoginRequest;
import com.example.springbootdemo.dto.request.RegisterRequest;
import com.example.springbootdemo.dto.response.AuthResponse;
import com.example.springbootdemo.exception.ConflictException;
import com.example.springbootdemo.exception.DataIntegrityException;
import com.example.springbootdemo.exception.UnauthorizedException;
import com.example.springbootdemo.repository.UserRepository;
import com.example.springbootdemo.security.JwtService;
import com.example.springbootdemo.service.AuthService;
import com.example.springbootdemo.util.Logging;
import com.example.springbootdemo.util.logging.ILogger;
import com.example.springbootdemo.util.logging.LoggerWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ILogger logger = new LoggerWrapper(getClass());

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        logger.debug(Logging.logEnter(Logging.mask(request.username()), Logging.mask(request.email())));

        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered");
        }
        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .build();
        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // Backstop for a race between the existsBy checks above and this save.
            throw new DataIntegrityException("Username or email was just taken by another registration");
        }

        String token = jwtService.generateToken(user);
        AuthResponse response = new AuthResponse(token, user.getId(), user.getUsername(), user.getRating());
        logger.info("New user registered: {}", Logging.mask(response.username()));
        logger.debug(Logging.logExit(Logging.mask(response.userId()), Logging.mask(response.username())));
        return response;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        logger.debug(Logging.logEnter(Logging.mask(request.username())));

        User user = userRepository
                .findByUsername(request.username())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password");
        }
        String token = jwtService.generateToken(user);

        AuthResponse response = new AuthResponse(token, user.getId(), user.getUsername(), user.getRating());
        logger.debug(Logging.logExit(Logging.mask(response.userId()), Logging.mask(response.username())));
        return response;
    }
}
