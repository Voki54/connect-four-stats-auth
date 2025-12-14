package com.example.authservice.service;

import com.example.authservice.dto.JwtResponse;
import com.example.authservice.dto.LoginRequest;
import com.example.authservice.dto.RefreshTokenRequest;
import com.example.authservice.dto.RegisterRequest;

public interface AuthService {

    JwtResponse login(LoginRequest request);

    JwtResponse refresh(RefreshTokenRequest request);

    JwtResponse register(RegisterRequest request);

    void logout(String email);
}

