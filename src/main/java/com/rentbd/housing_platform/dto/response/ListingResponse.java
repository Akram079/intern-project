package com.rentbd.housing_platform.dto.response;

import com.rentbd.housing_platform.enums.ListingType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ListingResponse {
    private Long id;
    private Long landlordId;
    private String landlordName;
    private String landlordPhone;
    private String title;
    private String description;
    private String address;
    private String area;
    private String city;
    private Double rent;
    private Integer bedrooms;
    private Integer bathrooms;
    private Integer size;
    private ListingType type;
    private List<String> images;
    private List<String> amenities;
    private Boolean isAvailable;
    private LocalDate createdAt;
}