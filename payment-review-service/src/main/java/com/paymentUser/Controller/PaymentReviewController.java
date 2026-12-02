package com.paymentUser.Controller;

import com.paymentUser.Repository.PaymentRepository;
import com.paymentUser.Repository.ReviewRepository;
import com.paymentUser.client.BookingClient;
import com.paymentUser.Dto.PaymentRequest;
import com.paymentUser.Dto.ReviewRequest;
import com.paymentUser.entity.Payment;
import com.paymentUser.entity.Review;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PaymentReviewController {

    private final PaymentRepository paymentRepository;
    private final ReviewRepository reviewRepository;
    private final BookingClient bookingClient;

    @PostMapping("/payments/pay")
    public ResponseEntity<?> processPayment(@Valid @RequestBody PaymentRequest req) {
        Long bookingId = req.getBookingId();

        if (paymentRepository.findByBookingId(bookingId).isPresent()) {
            throw new RuntimeException("Payment already done for this booking");
        }

        Map<String, Object> booking = bookingClient.getBookingById(bookingId);

        if (!"COMPLETED".equals(booking.get("status").toString())) {
            throw new RuntimeException("Booking must be COMPLETED before payment");
        }

        Payment payment = Payment.builder()
                .bookingId(bookingId)
                .customerId(Long.valueOf(booking.get("customerId").toString()))
                .providerId(Long.valueOf(booking.get("providerId").toString()))
                .amount(new BigDecimal(booking.get("quotedPrice").toString()))
                .paymentMode(req.getPaymentMode())
                .status("PAID")
                .transactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .paidAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(paymentRepository.save(payment));
    }

    @PostMapping("/reviews")
    public ResponseEntity<?> addReview(@Valid @RequestBody ReviewRequest req) {
        Long bookingId = req.getBookingId();

        if (reviewRepository.findByBookingId(bookingId).isPresent()) {
            throw new RuntimeException("Review already submitted for this booking");
        }

        Map<String, Object> booking = bookingClient.getBookingById(bookingId);

        if (!"COMPLETED".equals(booking.get("status").toString())) {
            throw new RuntimeException("You can only review COMPLETED bookings");
        }

        Review review = Review.builder()
                .bookingId(bookingId)
                .customerId(Long.valueOf(booking.get("customerId").toString()))
                .customerName(booking.get("customerName").toString())
                .providerId(Long.valueOf(booking.get("providerId").toString()))
                .rating(req.getRating())
                .comment(req.getComment())
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(reviewRepository.save(review));
    }

    @GetMapping("/reviews/provider/{providerId}")
    public List<Review> getProviderReviews(@PathVariable Long providerId) {
        return reviewRepository.findByProviderId(providerId);
    }

    @GetMapping("/booking-summary/{bookingId}")
    public ResponseEntity<?> getFullBookingRecord(@PathVariable Long bookingId) {
        Map<String, Object> booking = bookingClient.getBookingById(bookingId);
        Payment payment = paymentRepository.findByBookingId(bookingId).orElse(null);
        Review review = reviewRepository.findByBookingId(bookingId).orElse(null);

        return ResponseEntity.ok(Map.of(
                "bookingDetails", booking,
                "paymentDetails", payment != null ? payment : "PENDING",
                "reviewDetails", review != null ? review : "NOT_REVIEWED_YET"
        ));
    }
}