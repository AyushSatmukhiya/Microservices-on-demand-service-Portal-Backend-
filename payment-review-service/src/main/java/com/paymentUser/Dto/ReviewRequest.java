package com.paymentUser.Dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotNull(message = "Booking ID is required")
    @Positive(message = "Booking ID must be a positive number")
    private Long bookingId;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Less than expected value entered (Minimum rating is 1)")
    @Max(value = 5, message = "More than expected value entered (Maximum rating is 5)")
    private Integer rating;

    @NotBlank(message = "Review comment cannot be blank")
    @Size(min = 5, max = 500, message = "Comment must be between 5 and 500 characters")
    private String comment;
}