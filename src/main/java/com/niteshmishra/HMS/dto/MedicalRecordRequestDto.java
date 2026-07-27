package com.niteshmishra.HMS.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedicalRecordRequestDto {

    @NotBlank(message = "Diagnosis is required")
    private String diagnosis;

    private String treatmentPlan;
    private String notes;
    private LocalDate recordDate;
}