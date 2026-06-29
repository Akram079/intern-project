package com.rentbd.housing_platform.dto.request;

import com.rentbd.housing_platform.enums.BookingStatus;
import lombok.Data;

@Data
public class UpdateBookingStatusRequest {
    private BookingStatus status; // APPROVED or REJECTED only from landlord
}