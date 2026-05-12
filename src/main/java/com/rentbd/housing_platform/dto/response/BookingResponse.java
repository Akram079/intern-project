package com.rentbd.housing_platform.dto.response;

import com.rentbd.housing_platform.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {
    private Long id;
    private Long listingId;
    private String listingTitle;
    private String listingArea;
    private String listingCity;
    private Double listingRent;
    private String listingImage;
    private Long tenantId;
    private String tenantName;
    private String tenantPhone;
    private String tenantNid;
    private Long landlordId;
    private String landlordName;
    private String message;
    private BookingStatus status;
    private LocalDate createdAt;
    // Commission fields
    private Double commissionAmount;
    private Double landlordEarning;
}