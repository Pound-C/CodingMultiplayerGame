package com.example.springbootdemo.security;

import com.example.springbootdemo.domain.enums.UserRole;

/** Authentication principal carried in the SecurityContext for every JWT-authenticated request. */
public record AuthenticatedUser(Long id, String username, UserRole role) {}
