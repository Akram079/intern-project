package com.rentbd.housing_platform.repository;

import com.rentbd.housing_platform.entity.Payment;
import com.rentbd.housing_platform.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByTenantId(Long tenantId);
    List<Payment> findByLandlordId(Long landlordId);
    List<Payment> findByBookingId(Long bookingId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.booking.id = :bookingId AND p.status = 'COMPLETED'")
    Double getTotalPaidForBooking(@Param("bookingId") Long bookingId);

    List<Payment> findByStatus(PaymentStatus status);
}