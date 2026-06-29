package com.rentbd.housing_platform.dto.response;

import com.rentbd.housing_platform.enums.PaymentProvider;
import com.rentbd.housing_platform.enums.PaymentStatus;
import com.rentbd.housing_platform.enums.PaymentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponse {
    private Long id;
    private Long bookingId;
    private String listingTitle;
    private Double listingRent;
    private Long tenantId;
    private String tenantName;
    private Long landlordId;
    private String landlordName;
    private Double amount;
    private PaymentProvider provider;
    private String phoneNumber;
    private PaymentStatus status;
    private PaymentType paymentType;
    private Double totalPaid;
    private Double remainingDue;
    private LocalDate dueDate;
    private LocalDate createdAt;
}