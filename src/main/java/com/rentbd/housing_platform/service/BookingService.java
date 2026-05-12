package com.rentbd.housing_platform.service;

import com.rentbd.housing_platform.dto.request.CreateBookingRequest;
import com.rentbd.housing_platform.dto.response.BookingResponse;
import com.rentbd.housing_platform.entity.Booking;
import com.rentbd.housing_platform.entity.Listing;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.enums.BookingStatus;
import com.rentbd.housing_platform.repository.BookingRepository;
import com.rentbd.housing_platform.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ListingRepository listingRepository;

    // 5% platform commission on each approved booking
    private static final double COMMISSION_RATE = 0.05;

    public BookingResponse create(CreateBookingRequest request, User tenant) {
        Listing listing = listingRepository.findById(request.getListingId())
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        if (!listing.getIsAvailable()) {
            throw new RuntimeException("This listing is no longer available");
        }

        if (bookingRepository.existsByListingIdAndTenantId(listing.getId(), tenant.getId())) {
            throw new RuntimeException("You have already sent a request for this listing");
        }

        Booking booking = Booking.builder()
                .listing(listing)
                .tenant(tenant)
                .landlord(listing.getLandlord())
                .message(request.getMessage())
                .build();

        return toResponse(bookingRepository.save(booking));
    }

    public List<BookingResponse> getMyBookings(User tenant) {
        return bookingRepository.findByTenantId(tenant.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<BookingResponse> getLandlordBookings(User landlord) {
        return bookingRepository.findByLandlordId(landlord.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BookingResponse updateStatus(Long bookingId, BookingStatus status, User landlord) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getLandlord().getId().equals(landlord.getId())) {
            throw new RuntimeException("Not authorized to update this booking");
        }

        booking.setStatus(status);

        if (status == BookingStatus.APPROVED) {
            Listing listing = booking.getListing();
            listing.setIsAvailable(false);
            listingRepository.save(listing);

            // Reject all other pending bookings for same listing
            bookingRepository.findByLandlordId(landlord.getId())
                    .stream()
                    .filter(b -> b.getListing().getId().equals(listing.getId())
                            && !b.getId().equals(bookingId)
                            && b.getStatus() == BookingStatus.PENDING)
                    .forEach(b -> {
                        b.setStatus(BookingStatus.REJECTED);
                        bookingRepository.save(b);
                    });
        }

        return toResponse(bookingRepository.save(booking));
    }

    public BookingResponse toResponse(Booking booking) {
        Listing listing = booking.getListing();
        User tenant = booking.getTenant();
        User landlord = booking.getLandlord();

        double rent = listing.getRent();
        double commission = 0.0;
        double landlordEarning = 0.0;

        // Only calculate commission for approved bookings
        if (booking.getStatus() == BookingStatus.APPROVED) {
            commission = Math.round(rent * COMMISSION_RATE * 100.0) / 100.0;
            landlordEarning = Math.round((rent - commission) * 100.0) / 100.0;
        }

        return BookingResponse.builder()
                .id(booking.getId())
                .listingId(listing.getId())
                .listingTitle(listing.getTitle())
                .listingArea(listing.getArea())
                .listingCity(listing.getCity())
                .listingRent(listing.getRent())
                .listingImage(listing.getImages() != null && !listing.getImages().isEmpty()
                        ? listing.getImages().get(0) : null)
                .tenantId(tenant.getId())
                .tenantName(tenant.getName())
                .tenantPhone(tenant.getPhone())
                .tenantNid(tenant.getNid())
                .landlordId(landlord.getId())
                .landlordName(landlord.getName())
                .message(booking.getMessage())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .commissionAmount(commission)
                .landlordEarning(landlordEarning)
                .build();
    }
}