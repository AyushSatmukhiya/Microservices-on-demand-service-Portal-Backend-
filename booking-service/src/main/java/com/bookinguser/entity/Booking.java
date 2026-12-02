package com.bookinguser.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;
    private String customerName;
    private Long providerId;
    private String providerName;
    private Long listingId;
    private String serviceTitle;
    private BigDecimal quotedPrice;
    private String serviceAddress;
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;
}