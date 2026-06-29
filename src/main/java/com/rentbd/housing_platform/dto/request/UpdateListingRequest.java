package com.rentbd.housing_platform.dto.request;

import com.rentbd.housing_platform.enums.ListingType;
import lombok.Data;

import java.util.List;

@Data
public class UpdateListingRequest {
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
}