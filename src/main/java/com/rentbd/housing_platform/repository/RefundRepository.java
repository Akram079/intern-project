package com.rentbd.housing_platform.repository;

import com.rentbd.housing_platform.entity.Refund;
import com.rentbd.housing_platform.enums.RefundStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Long> {
    List<Refund> findByTenantId(Long tenantId);
    List<Refund> findByBookingId(Long bookingId);
    List<Refund> findByStatus(RefundStatus status);
    boolean existsByBookingIdAndStatus(Long bookingId, RefundStatus status);
}