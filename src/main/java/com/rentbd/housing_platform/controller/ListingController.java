package com.rentbd.housing_platform.controller;

import com.rentbd.housing_platform.dto.request.CreateListingRequest;
import com.rentbd.housing_platform.dto.request.UpdateListingRequest;
import com.rentbd.housing_platform.dto.response.ListingResponse;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.service.ListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService listingService;

    // Public — get all available
    @GetMapping
    public ResponseEntity<List<ListingResponse>> getAll() {
        return ResponseEntity.ok(listingService.getAllAvailable());
    }

    // Public — search with filters
    @GetMapping("/search")
    public ResponseEntity<List<ListingResponse>> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Double minRent,
            @RequestParam(required = false) Double maxRent
    ) {
        return ResponseEntity.ok(listingService.search(query, area, type, minRent, maxRent));
    }

    // Public — get single listing
    @GetMapping("/{id}")
    public ResponseEntity<ListingResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(listingService.getById(id));
    }

    // Landlord — get my listings
    @GetMapping("/my")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<List<ListingResponse>> getMyListings(
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(listingService.getByLandlord(currentUser.getId()));
    }

    // Landlord — create listing
    @PostMapping
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ListingResponse> create(
            @RequestBody CreateListingRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(listingService.create(request, currentUser));
    }

    // Landlord/Admin — delete listing
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('LANDLORD', 'ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser
    ) {
        listingService.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    // Admin — toggle availability
    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ListingResponse> toggleAvailability(@PathVariable Long id) {
        return ResponseEntity.ok(listingService.toggleAvailability(id));
    }

    // Add this endpoint to ListingController
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('LANDLORD')")
    public ResponseEntity<ListingResponse> update(
            @PathVariable Long id,
            @RequestBody UpdateListingRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return ResponseEntity.ok(listingService.update(id, request, currentUser));
    }
}