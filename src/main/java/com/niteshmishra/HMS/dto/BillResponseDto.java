package com.niteshmishra.HMS.dto;

import com.niteshmishra.HMS.entity.PaymentStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BillResponseDto {
    private Long id;
    private Long appointmentId;
    private Long patientId;
    private String patientName;
    private Double amount;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private LocalDateTime issuedDate;
    private LocalDateTime paidDate;
}