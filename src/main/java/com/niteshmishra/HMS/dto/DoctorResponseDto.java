package com.niteshmishra.HMS.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DoctorResponseDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String specialization;
    private String qualification;
    private String phone;
    private String email;
    private Integer yearsOfExperience;
    private Double consultationFee;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}