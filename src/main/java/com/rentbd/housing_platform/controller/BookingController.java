package com.rentbd.housing_platform.controller;

import com.rentbd.housing_platform.dto.request.CreateBookingRequest;
import com.rentbd.housing_platform.dto.request.UpdateBookingStatusRequest;
import com.rentbd.housing_platform.dto.response.BookingResponse;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    // Tenant — send booking request
    @PostMapping
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<BookingResponse> create(
            @RequestBody CreateBookingRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(bookingService.create(request, currentUser));
    }

    // Tenant — get my booking requests
    @GetMapping("/my")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(bookingService.getMyBookings(currentUser));
    }

    // Landlord — get incoming requests
    @GetMapping("/landlord")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<List<BookingResponse>> getLandlordBookings(
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(bookingService.getLandlordBookings(currentUser));
    }

    // Landlord — approve or reject
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<BookingResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateBookingStatusRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(
                bookingService.updateStatus(id, request.getStatus(), currentUser)
        );
    }


    // Add this to BookingController.java
// Tenant cancels their booking
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        bookingService.cancelBooking(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    // Check if tenant has booking for listing
    @GetMapping("/check/{listingId}")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<Boolean> checkBooking(
            @PathVariable Long listingId,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(bookingService.hasBooking(listingId, currentUser.getId()));
    }

    // Get booking for specific listing by tenant
    @GetMapping("/listing/{listingId}")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<BookingResponse> getBookingForListing(
            @PathVariable Long listingId,
            @AuthenticationPrincipal User currentUser
    ) {
        BookingResponse booking = bookingService.getBookingByListingAndTenant(
                listingId, currentUser.getId()
        );
        if (booking == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(booking);
    }


}