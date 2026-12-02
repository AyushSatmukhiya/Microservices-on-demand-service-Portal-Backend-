package com.bookinguser.Dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BookingRequest {

    @NotNull(message = "Customer ID is required")
    @Positive(message = "Customer ID must be a positive number")
    private Long customerId;

    @NotNull(message = "Listing ID is required")
    @Positive(message = "Listing ID must be a positive number")
    private Long listingId;

    @NotBlank(message = "Service address is required")
    @Size(min = 10, max = 250, message = "Service address must be between 10 and 250 characters")
    private String serviceAddress;
}