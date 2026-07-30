package com.niteshmishra.HMS.dto;

import com.niteshmishra.HMS.entity.Role;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponseDto {
    private Long userId;
    private String username;
    private Role role;
    private String token;
}