package com.rentbd.housing_platform.service;

import com.rentbd.housing_platform.dto.request.CreateListingRequest;
import com.rentbd.housing_platform.dto.request.UpdateListingRequest;
import com.rentbd.housing_platform.dto.response.ListingResponse;
import com.rentbd.housing_platform.entity.*;
import com.rentbd.housing_platform.enums.BookingStatus;
import com.rentbd.housing_platform.enums.ListingType;
import com.rentbd.housing_platform.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.rentbd.housing_platform.entity.Booking;
import com.rentbd.housing_platform.entity.Payment;
import com.rentbd.housing_platform.entity.Refund;
import com.rentbd.housing_platform.repository.BookingRepository;
import com.rentbd.housing_platform.repository.PaymentRepository;
import com.rentbd.housing_platform.repository.RefundRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ListingService {

    private final ListingRepository listingRepository;

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    // Get all available listings
    public List<ListingResponse> getAllAvailable() {
        return listingRepository.findByIsAvailableTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Search listings with filters
    public List<ListingResponse> search(
            String query,
            String area,
            String type,
            Double minRent,
            Double maxRent
    ) {
        ListingType listingType = null;
        if (type != null && !type.isBlank()) {
            try {
                listingType = ListingType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        return listingRepository.searchListings(
                query,
                area,
                listingType,
                minRent,
                maxRent
        ).stream().map(this::toResponse).toList();
    }

    // Get single listing by id
    public ListingResponse getById(Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        return toResponse(listing);
    }

    // Get all listings by landlord
    public List<ListingResponse> getByLandlord(Long landlordId) {
        return listingRepository.findByLandlordId(landlordId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Create listing
    public ListingResponse create(CreateListingRequest request, User landlord) {
        Listing listing = Listing.builder()
                .landlord(landlord)
                .title(request.getTitle())
                .description(request.getDescription())
                .address(request.getAddress())
                .area(request.getArea())
                .city(request.getCity())
                .rent(request.getRent())
                .bedrooms(request.getBedrooms())
                .bathrooms(request.getBathrooms())
                .size(request.getSize())
                .type(request.getType())
                .images(request.getImages())
                .amenities(request.getAmenities())
                .build();

        return toResponse(listingRepository.save(listing));
    }

    // Delete listing
    public void delete(Long id, User currentUser) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        boolean isOwner = listing.getLandlord().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Not authorized to delete this listing");
        }

        // Delete related bookings first to avoid FK constraint
        List<Booking> bookings = bookingRepository.findByListingId(listing.getId());
        for (Booking booking : bookings) {
            // Delete payments for each booking
            List<Payment> payments = paymentRepository.findByBookingId(booking.getId());
            for (Payment payment : payments) {
                // Delete refunds for each payment
                List<Refund> refunds = refundRepository.findByBookingId(booking.getId());
                refundRepository.deleteAll(refunds);
            }
            paymentRepository.deleteAll(payments);
        }
        bookingRepository.deleteAll(bookings);

        // Now safe to delete listing
        listingRepository.delete(listing);
    }

    // Toggle availability (admin)
    public ListingResponse toggleAvailability(Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        listing.setIsAvailable(!listing.getIsAvailable());
        return toResponse(listingRepository.save(listing));
    }

    // Map entity to response
    public ListingResponse toResponse(Listing listing) {
        return ListingResponse.builder()
                .id(listing.getId())
                .landlordId(listing.getLandlord().getId())
                .landlordName(listing.getLandlord().getName())
                .landlordPhone(listing.getLandlord().getPhone())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .address(listing.getAddress())
                .area(listing.getArea())
                .city(listing.getCity())
                .rent(listing.getRent())
                .bedrooms(listing.getBedrooms())
                .bathrooms(listing.getBathrooms())
                .size(listing.getSize())
                .type(listing.getType())
                .images(listing.getImages())
                .amenities(listing.getAmenities())
                .isAvailable(listing.getIsAvailable())
                .createdAt(listing.getCreatedAt())
                .build();
    }

    public ListingResponse update(Long id, UpdateListingRequest request, User landlord) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Listing not found"));

        if (!listing.getLandlord().getId().equals(landlord.getId())) {
            throw new RuntimeException("Not authorized to edit this listing");
        }

        // Check if any PENDING bookings exist — landlord must reject all first
        List<Booking> pendingBookings = bookingRepository.findByListingId(listing.getId())
                .stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .toList();

        if (!pendingBookings.isEmpty()) {
            throw new RuntimeException(
                    "You have " + pendingBookings.size() + " pending booking request(s). " +
                            "Please reject all pending requests before editing this listing."
            );
        }

        // Check if any active (payment due / partially paid) bookings exist
        List<Booking> activeBookings = bookingRepository.findByListingId(listing.getId())
                .stream()
                .filter(b -> b.getStatus() == BookingStatus.PAYMENT_DUE
                        || b.getStatus() == BookingStatus.PARTIALLY_PAID
                        || b.getStatus() == BookingStatus.FULLY_PAID)
                .toList();

        if (!activeBookings.isEmpty()) {
            throw new RuntimeException(
                    "This listing has an active rental. It cannot be edited."
            );
        }

        // Apply updates
        if (request.getTitle() != null) listing.setTitle(request.getTitle());
        if (request.getDescription() != null) listing.setDescription(request.getDescription());
        if (request.getAddress() != null) listing.setAddress(request.getAddress());
        if (request.getArea() != null) listing.setArea(request.getArea());
        if (request.getCity() != null) listing.setCity(request.getCity());
        if (request.getRent() != null) listing.setRent(request.getRent());
        if (request.getBedrooms() != null) listing.setBedrooms(request.getBedrooms());
        if (request.getBathrooms() != null) listing.setBathrooms(request.getBathrooms());
        if (request.getSize() != null) listing.setSize(request.getSize());
        if (request.getType() != null) listing.setType(request.getType());
        if (request.getImages() != null) listing.setImages(request.getImages());
        if (request.getAmenities() != null) listing.setAmenities(request.getAmenities());

        return toResponse(listingRepository.save(listing));
    }


}