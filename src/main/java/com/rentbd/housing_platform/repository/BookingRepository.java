package com.rentbd.housing_platform.repository;

import com.rentbd.housing_platform.entity.Booking;
import com.rentbd.housing_platform.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTenantId(Long tenantId);
    List<Booking> findByLandlordId(Long landlordId);
    List<Booking> findByListingId(Long listingId);
    List<Booking> findByLandlordIdAndStatus(Long landlordId, BookingStatus status);
    Optional<Booking> findByListingIdAndTenantId(Long listingId, Long tenantId);
    boolean existsByListingIdAndTenantId(Long listingId, Long tenantId);
}