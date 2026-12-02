package com.bookinguser.Controller;

import com.bookinguser.Dto.BookingRequest;
import com.bookinguser.Repository.BookingRepository;
import com.bookinguser.client.CatalogClient;
import com.bookinguser.client.UserClient;
import com.bookinguser.entity.Booking;
import com.bookinguser.entity.BookingStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingRepository bookingRepository;
    private final UserClient userClient;
    private final CatalogClient catalogClient;

    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequest req) {
        Long customerId = req.getCustomerId();
        Long listingId = req.getListingId();

        Map<String, Object> customer = userClient.getUserById(customerId);
        Map<String, Object> listing = catalogClient.getListingById(listingId);

        if (!Boolean.parseBoolean(listing.get("available").toString())) {
            throw new RuntimeException("Service currently unavailable for booking");
        }

        Booking booking = Booking.builder()
                .customerId(customerId)
                .customerName(customer.get("fullName").toString())
                .providerId(Long.valueOf(listing.get("providerId").toString()))
                .providerName(listing.get("providerName").toString())
                .listingId(listingId)
                .serviceTitle(listing.get("title").toString())
                .quotedPrice(new BigDecimal(listing.get("hourlyRate").toString()))
                .serviceAddress(req.getServiceAddress())
                .createdAt(LocalDateTime.now())
                .status(BookingStatus.REQUESTED)
                .build();

        return ResponseEntity.ok(bookingRepository.save(booking));
    }

    @PatchMapping("/{id}/status")
    public Booking updateStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    @GetMapping("/{id}")
    public Booking getBookingById(@PathVariable Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + id));
    }

    @GetMapping("/customer/{customerId}")
    public List<Booking> getCustomerBookings(@PathVariable Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }
}