package com.example.springbootdemo.service;

import com.example.springbootdemo.dto.request.LoginRequest;
import com.example.springbootdemo.dto.request.RegisterRequest;
import com.example.springbootdemo.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
