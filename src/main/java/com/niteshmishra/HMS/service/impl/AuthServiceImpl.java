package com.niteshmishra.HMS.service.impl;

import com.niteshmishra.HMS.dto.AuthResponseDto;
import com.niteshmishra.HMS.dto.RegisterRequestDto;
import com.niteshmishra.HMS.entity.User;
import com.niteshmishra.HMS.exception.DuplicateResourceException;
import com.niteshmishra.HMS.repository.UserRepository;
import com.niteshmishra.HMS.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.niteshmishra.HMS.dto.LoginRequestDto;
import com.niteshmishra.HMS.exception.ResourceNotFoundException;
import com.niteshmishra.HMS.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponseDto register(RegisterRequestDto requestDto) {

        if (userRepository.existsByUsername(requestDto.getUsername())) {
            throw new DuplicateResourceException("Username already taken: " + requestDto.getUsername());
        }

        User user = User.builder()
                .username(requestDto.getUsername())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .role(requestDto.getRole())
                .linkedPatientId(requestDto.getLinkedPatientId())
                .linkedDoctorId(requestDto.getLinkedDoctorId())
                .build();

        User saved = userRepository.save(user);

        return AuthResponseDto.builder()
                .userId(saved.getId())
                .username(saved.getUsername())
                .role(saved.getRole())
                .token(null)
                .build();
    }

    @Override
    public AuthResponseDto login(LoginRequestDto requestDto) {

        User user = userRepository.findByUsername(requestDto.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return AuthResponseDto.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .token(token)
                .build();
    }
}