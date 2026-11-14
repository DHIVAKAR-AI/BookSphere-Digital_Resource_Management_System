package com.librarium.service;

import com.librarium.dto.AuthResponseDTO;
import com.librarium.dto.LoginRequestDTO;
import com.librarium.dto.SignupRequestDTO;
import com.librarium.dto.UserResponseDTO;

public interface AuthService {

    AuthResponseDTO login(LoginRequestDTO request);

    AuthResponseDTO signup(SignupRequestDTO request);

    UserResponseDTO getCurrentUser(String token);

    void logout(String token);
}

