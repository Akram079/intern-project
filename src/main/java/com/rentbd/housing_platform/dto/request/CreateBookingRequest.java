package com.rentbd.housing_platform.dto.request;

import lombok.Data;

@Data
public class CreateBookingRequest {
    private Long listingId;
    private String message;
}