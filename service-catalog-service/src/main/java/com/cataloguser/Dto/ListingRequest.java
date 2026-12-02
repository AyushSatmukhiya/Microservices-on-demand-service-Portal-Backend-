package com.cataloguser.Dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ListingRequest {

    @NotNull(message = "Provider ID is required")
    @Positive(message = "Provider ID must be a positive number")
    private Long providerId;

    @NotNull(message = "Category ID is required")
    @Positive(message = "Category ID must be a positive number")
    private Long categoryId;

    @NotBlank(message = "Service title is required")
    @Size(min = 5, max = 100, message = "Service title must be between 5 and 100 characters")
    private String title;

    @NotBlank(message = "Service description is required")
    @Size(min = 10, max = 500, message = "Description must be between 10 and 500 characters")
    private String description;

    @NotNull(message = "Hourly rate is required")
    @DecimalMin(value = "50.0", message = "Hourly rate must be at least 50")
    @DecimalMax(value = "50000.0", message = "More than expected value entered (Maximum hourly rate is 50000)")
    private BigDecimal hourlyRate;

    @NotBlank(message = "City is required")
    private String city;
}