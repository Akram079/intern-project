package com.rentbd.housing_platform.service;

import com.rentbd.housing_platform.dto.request.CreateListingRequest;
import com.rentbd.housing_platform.dto.response.ListingResponse;
import com.rentbd.housing_platform.entity.Listing;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.enums.ListingType;
import com.rentbd.housing_platform.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListingService {

    private final ListingRepository listingRepository;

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
}