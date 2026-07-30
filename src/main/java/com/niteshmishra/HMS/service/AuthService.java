package com.niteshmishra.HMS.service;

import com.niteshmishra.HMS.dto.AuthResponseDto;
import com.niteshmishra.HMS.dto.LoginRequestDto;
import com.niteshmishra.HMS.dto.RegisterRequestDto;

public interface AuthService {
    AuthResponseDto register(RegisterRequestDto requestDto);
    AuthResponseDto login(LoginRequestDto requestDto);
}