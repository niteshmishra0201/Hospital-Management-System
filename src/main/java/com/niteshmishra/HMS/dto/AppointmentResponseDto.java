package com.niteshmishra.HMS.dto;

import com.niteshmishra.HMS.entity.AppointmentStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppointmentResponseDto {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private LocalDateTime appointmentDateTime;
    private AppointmentStatus status;
    private String reasonForVisit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}