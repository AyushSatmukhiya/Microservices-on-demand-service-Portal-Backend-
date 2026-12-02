package com.paymentUser.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class PaymentRequest {

    @NotNull(message = "Booking ID is required")
    @Positive(message = "Booking ID must be a positive number")
    private Long bookingId;

    @NotBlank(message = "Payment mode is required")
    @Pattern(regexp = "^(UPI|CARD|CASH)$", message = "Invalid payment mode! Allowed values: UPI, CARD, or CASH")
    private String paymentMode;
}