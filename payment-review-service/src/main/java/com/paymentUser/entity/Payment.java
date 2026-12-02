package com.paymentUser.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    
    @NotNull(message = "Booking ID is required")
    @Positive(message = "Booking ID must be a valid positive number")
    @Column(unique = true, nullable = false)
    private Long bookingId;

    private Long customerId;
    private Long providerId;
    private BigDecimal amount;
    
    @NotBlank(message = "Payment mode is required")
    @Pattern(regexp = "^(UPI|CARD|CASH)$", message = "Invalid payment mode! Allowed values are: UPI, CARD, or CASH")
    private String paymentMode;
    private String status;
    private String transactionId;
    private LocalDateTime paidAt;
    @PrePersist
    protected void onCreate() {
        if (this.paidAt == null) {
            this.paidAt = LocalDateTime.now();
        }
    }
}