package com.rentbd.housing_platform.service;

import com.rentbd.housing_platform.dto.response.BookingResponse;
import com.rentbd.housing_platform.dto.response.ListingResponse;
import com.rentbd.housing_platform.dto.response.UserResponse;
import com.rentbd.housing_platform.entity.Booking;
import com.rentbd.housing_platform.entity.Listing;
import com.rentbd.housing_platform.entity.Payment;
import com.rentbd.housing_platform.entity.Refund;
import com.rentbd.housing_platform.entity.User;
import com.rentbd.housing_platform.enums.BookingStatus;
import com.rentbd.housing_platform.repository.BookingRepository;
import com.rentbd.housing_platform.repository.ListingRepository;
import com.rentbd.housing_platform.repository.PaymentRepository;
import com.rentbd.housing_platform.repository.RefundRepository;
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
    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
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

        // Delete tenant bookings and their payments
        List<Booking> tenantBookings = bookingRepository.findByTenantId(id);
        for (Booking booking : tenantBookings) {
            refundRepository.deleteAll(refundRepository.findByBookingId(booking.getId()));
            paymentRepository.deleteAll(paymentRepository.findByBookingId(booking.getId()));
        }
        bookingRepository.deleteAll(tenantBookings);

        // Delete landlord listings and all related data
        List<Listing> listings = listingRepository.findByLandlordId(id);
        for (Listing listing : listings) {
            List<Booking> listingBookings = bookingRepository.findByListingId(listing.getId());
            for (Booking booking : listingBookings) {
                refundRepository.deleteAll(refundRepository.findByBookingId(booking.getId()));
                paymentRepository.deleteAll(paymentRepository.findByBookingId(booking.getId()));
            }
            bookingRepository.deleteAll(listingBookings);
        }
        listingRepository.deleteAll(listings);

        // Delete remaining landlord bookings
        List<Booking> landlordBookings = bookingRepository.findByLandlordId(id);
        for (Booking booking : landlordBookings) {
            refundRepository.deleteAll(refundRepository.findByBookingId(booking.getId()));
            paymentRepository.deleteAll(paymentRepository.findByBookingId(booking.getId()));
        }
        bookingRepository.deleteAll(landlordBookings);

        userRepository.delete(user);
    }

    public List<ListingResponse> getAllListings() {
        return listingRepository.findAll()
                .stream()
                .map(listingService::toResponse)
                .toList();
    }

    public List<BookingResponse> getAllBookings() {
        return bookingService.getAllBookings();
    }

    public Map<String, Object> getStats() {
        long totalUsers = userRepository.count();
        long totalListings = listingRepository.count();
        long availableListings = listingRepository.findByIsAvailableTrue().size();

        List<Booking> allBookings = bookingRepository.findAll();
        long totalBookings = allBookings.size();

        long pendingBookings = allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .count();

        long approvedBookings = allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.PAYMENT_DUE
                        || b.getStatus() == BookingStatus.PARTIALLY_PAID
                        || b.getStatus() == BookingStatus.FULLY_PAID)
                .count();

        // Calculate commission from ACTUAL payments — 5% of each payment amount
        List<Payment> allPayments = paymentRepository.findAll();
        double systemRevenue = allPayments.stream()
                .mapToDouble(p -> p.getAmount() * 0.05)
                .sum();
        systemRevenue = Math.round(systemRevenue * 100.0) / 100.0;

        // Total payment volume
        double totalPaymentVolume = allPayments.stream()
                .mapToDouble(Payment::getAmount)
                .sum();
        totalPaymentVolume = Math.round(totalPaymentVolume * 100.0) / 100.0;

        return Map.of(
                "totalUsers", totalUsers,
                "totalListings", totalListings,
                "totalBookings", totalBookings,
                "availableListings", availableListings,
                "pendingBookings", pendingBookings,
                "approvedBookings", approvedBookings,
                "systemRevenue", systemRevenue,
                "totalPaymentVolume", totalPaymentVolume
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