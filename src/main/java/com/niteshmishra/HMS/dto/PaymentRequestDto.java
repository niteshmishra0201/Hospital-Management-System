package com.niteshmishra.HMS.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentRequestDto {

    @NotBlank(message = "Payment method is required")
    private String paymentMethod;
}