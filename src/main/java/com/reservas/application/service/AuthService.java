package com.reservas.application.service;

import com.reservas.domain.exception.EmailAlreadyExistsException;
import com.reservas.domain.exception.InvalidCredentialsException;
import com.reservas.domain.model.User;
import com.reservas.domain.repository.UserRepository;
import com.reservas.infrastructure.security.JwtTokenProvider;
import com.reservas.presentation.dto.AuthResponse;
import com.reservas.presentation.dto.LoginRequest;
import com.reservas.presentation.dto.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        User user = User.createCustomer(request.email(), passwordEncoder.encode(request.password()), request.fullName());
        User savedUser = userRepository.save(user);

        String token = jwtTokenProvider.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(savedUser.getEmail())
                        .password(savedUser.getPassword())
                        .roles(savedUser.getRole().name())
                        .build(),
                savedUser.getId(),
                savedUser.getRole().name()
        );

        return buildAuthResponse(token, savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtTokenProvider.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(user.getEmail())
                        .password(user.getPassword())
                        .roles(user.getRole().name())
                        .build(),
                user.getId(),
                user.getRole().name()
        );

        return buildAuthResponse(token, user);
    }

    private AuthResponse buildAuthResponse(String token, User user) {
        return new AuthResponse(
                token,
                "Bearer",
                3600,
                user.getRole().name(),
                new AuthResponse.UserResponse(
                        user.getId().toString(),
                        user.getEmail(),
                        user.getFullName(),
                        user.getRole().name(),
                        user.getCreatedAt()
                )
        );
    }
}
