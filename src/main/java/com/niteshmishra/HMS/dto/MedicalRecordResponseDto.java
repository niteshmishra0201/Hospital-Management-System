package com.niteshmishra.HMS.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedicalRecordResponseDto {
    private Long id;
    private String diagnosis;
    private String treatmentPlan;
    private String notes;
    private LocalDate recordDate;
    private LocalDateTime createdAt;
}