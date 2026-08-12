package com.example.springbootdemo.dto.response;

public record AuthResponse(String token, Long userId, String username, Integer rating) {}
