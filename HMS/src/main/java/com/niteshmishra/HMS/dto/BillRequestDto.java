package com.niteshmishra.HMS.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BillRequestDto {

    @NotNull(message = "Appointment id is required")
    private Long appointmentId;
}