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

    private static final double COMMISSION_RATE = 0.05;

    // ─── Create booking request ──────────────────────────────────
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

    // ─── Tenant: get my bookings ─────────────────────────────────
    public List<BookingResponse> getMyBookings(User tenant) {
        return bookingRepository.findByTenantId(tenant.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ─── Landlord: get incoming requests ────────────────────────
    public List<BookingResponse> getLandlordBookings(User landlord) {
        return bookingRepository.findByLandlordId(landlord.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ─── Landlord: approve or reject ────────────────────────────
    public BookingResponse updateStatus(Long bookingId, BookingStatus status, User landlord) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getLandlord().getId().equals(landlord.getId())) {
            throw new RuntimeException("Not authorized to update this booking");
        }

        if (status == BookingStatus.APPROVED) {
            // Landlord approval → set to PAYMENT_DUE
            booking.setStatus(BookingStatus.PAYMENT_DUE);

            // Mark listing unavailable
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

        } else if (status == BookingStatus.REJECTED) {
            booking.setStatus(BookingStatus.REJECTED);
        } else {
            throw new RuntimeException("Landlord can only APPROVE or REJECT bookings");
        }

        return toResponse(bookingRepository.save(booking));
    }

    // ─── Tenant: cancel booking ──────────────────────────────────
    public void cancelBooking(Long bookingId, User tenant) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getTenant().getId().equals(tenant.getId())) {
            throw new RuntimeException("Not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.FULLY_PAID) {
            throw new RuntimeException("Cannot cancel a fully paid booking. Request a refund instead.");
        }

        // Restore listing if it was taken
        if (booking.getStatus() == BookingStatus.PAYMENT_DUE
                || booking.getStatus() == BookingStatus.PARTIALLY_PAID
                || booking.getStatus() == BookingStatus.APPROVED) {
            Listing listing = booking.getListing();
            listing.setIsAvailable(true);
            listingRepository.save(listing);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    // ─── Check if tenant has booking for listing ─────────────────
    public boolean hasBooking(Long listingId, Long tenantId) {
        return bookingRepository.existsByListingIdAndTenantId(listingId, tenantId);
    }

    // ─── Get booking by listing and tenant ───────────────────────
    public BookingResponse getBookingByListingAndTenant(Long listingId, Long tenantId) {
        return bookingRepository.findByListingIdAndTenantId(listingId, tenantId)
                .map(this::toResponse)
                .orElse(null);
    }

    // ─── Admin: get all bookings ─────────────────────────────────
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ─── Mapper ──────────────────────────────────────────────────
    public BookingResponse toResponse(Booking booking) {
        Listing listing = booking.getListing();
        User tenant = booking.getTenant();
        User landlord = booking.getLandlord();

        double rent = listing.getRent();
        double commission = 0.0;
        double landlordEarning = 0.0;

        if (booking.getStatus() == BookingStatus.FULLY_PAID) {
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