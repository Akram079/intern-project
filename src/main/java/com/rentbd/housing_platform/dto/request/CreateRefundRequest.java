package com.rentbd.housing_platform.dto.request;

import lombok.Data;

@Data
public class CreateRefundRequest {
    private Long bookingId;
    private Long paymentId;
    private String reason;
    private Double amount;
}