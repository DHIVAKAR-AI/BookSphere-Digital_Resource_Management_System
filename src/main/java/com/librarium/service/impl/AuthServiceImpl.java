package com.librarium.service.impl;

import com.librarium.dto.AuthResponseDTO;
import com.librarium.dto.LoginRequestDTO;
import com.librarium.dto.SignupRequestDTO;
import com.librarium.dto.UserResponseDTO;
import com.librarium.entity.User;
import com.librarium.exception.BadRequestException;
import com.librarium.exception.ResourceNotFoundException;
import com.librarium.repository.UserRepository;
import com.librarium.service.AuthService;
import com.librarium.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    
    // In-memory token to userId session map
    private final Map<String, Long> activeSessions = new ConcurrentHashMap<>();

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public AuthResponseDTO login(LoginRequestDTO request) {
        String input = request.getUsernameOrEmail().trim();
        User user = userRepository.findByUsernameOrEmail(input)
                .orElseThrow(() -> new BadRequestException("Invalid username or password."));

        boolean isValid = PasswordUtil.verifyPassword(request.getPassword(), user.getPassword());
        if (!isValid) {
            throw new BadRequestException("Invalid username or password.");
        }

        String token = UUID.randomUUID().toString();
        activeSessions.put(token, user.getId());

        return new AuthResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                token,
                "Login successful. Welcome back, " + user.getFullName() + "!"
        );
    }

    @Override
    public AuthResponseDTO signup(SignupRequestDTO request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BadRequestException("Username \"" + username + "\" is already taken.");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("An account with email \"" + email + "\" already exists.");
        }

        String hashedPassword = PasswordUtil.hashPassword(request.getPassword());
        String role = request.getRole() != null && !request.getRole().trim().isEmpty() 
                ? request.getRole().trim().toUpperCase() 
                : "STUDENT";

        User user = new User(
                username,
                email,
                hashedPassword,
                request.getFullName().trim(),
                role
        );

        User savedUser = userRepository.save(user);

        String token = UUID.randomUUID().toString();
        activeSessions.put(token, savedUser.getId());

        return new AuthResponseDTO(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getFullName(),
                savedUser.getRole(),
                token,
                "Account created successfully. Welcome to Librarium!"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUser(String token) {
        if (token == null || !activeSessions.containsKey(token)) {
            throw new ResourceNotFoundException("No active session found. Please sign in.");
        }

        Long userId = activeSessions.get(token);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        return UserResponseDTO.fromEntity(user);
    }

    @Override
    public void logout(String token) {
        if (token != null) {
            activeSessions.remove(token);
        }
    }
}

