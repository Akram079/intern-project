package com.rentbd.housing_platform.dto.request;

import com.rentbd.housing_platform.enums.PaymentProvider;
import lombok.Data;

@Data
public class CreatePaymentRequest {
    private Long bookingId;
    private Double amount;
    private PaymentProvider provider;
    private String phoneNumber;
}