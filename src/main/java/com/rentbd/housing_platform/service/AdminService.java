package com.rentbd.housing_platform.service;
import com.rentbd.housing_platform.enums.BookingStatus;
import com.rentbd.housing_platform.entity.Booking;
import java.util.List;
import com.rentbd.housing_platform.dto.response.BookingResponse;
import com.rentbd.housing_platform.dto.response.ListingResponse;
import com.rentbd.housing_platform.dto.response.UserResponse;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.repository.BookingRepository;
import com.rentbd.housing_platform.repository.ListingRepository;
import com.rentbd.housing_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ListingRepository listingRepository;
    private final BookingRepository bookingRepository;
    private final ListingService listingService;
    private final BookingService bookingService;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toUserResponse)
                .toList();
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userRepository.delete(user);
    }

    public List<ListingResponse> getAllListings() {
        return listingRepository.findAll()
                .stream()
                .map(listingService::toResponse)
                .toList();
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(bookingService::toResponse)
                .toList();
    }
    public Map<String, Object> getStats() {
        long totalUsers = userRepository.count();
        long totalListings = listingRepository.count();
        long totalBookings = bookingRepository.count();
        long availableListings = listingRepository.findByIsAvailableTrue().size();

        List<Booking> allBookings = bookingRepository.findAll();

        long pendingBookings = allBookings.stream()
                .filter(b -> b.getStatus().name().equals("PENDING"))
                .count();

        long approvedBookings = allBookings.stream()
                .filter(b -> b.getStatus().name().equals("APPROVED"))
                .count();

        // System revenue = 5% commission on each approved booking's rent
        double systemRevenue = allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.APPROVED)
                .mapToDouble(b -> b.getListing().getRent() * 0.05)
                .sum();

        systemRevenue = Math.round(systemRevenue * 100.0) / 100.0;

        return Map.of(
                "totalUsers", totalUsers,
                "totalListings", totalListings,
                "totalBookings", totalBookings,
                "availableListings", availableListings,
                "pendingBookings", pendingBookings,
                "approvedBookings", approvedBookings,
                "systemRevenue", systemRevenue
        );
    }

    public UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .nid(user.getNid())
                .createdAt(user.getCreatedAt())
                .build();
    }
}