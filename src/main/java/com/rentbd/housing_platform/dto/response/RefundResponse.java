package com.rentbd.housing_platform.dto.response;

import com.rentbd.housing_platform.enums.RefundStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundResponse {
    private Long id;
    private Long paymentId;
    private Long bookingId;
    private String listingTitle;
    private Long tenantId;
    private String tenantName;
    private String reason;
    private RefundStatus status;
    private Double amount;
    private LocalDate createdAt;
}