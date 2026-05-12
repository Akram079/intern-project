package com.rentbd.housing_platform.repository;

import com.rentbd.housing_platform.entity.Listing;
import com.rentbd.housing_platform.enums.ListingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    List<Listing> findByLandlordId(Long landlordId);

    List<Listing> findByIsAvailableTrue();

    @Query("""
        SELECT l FROM Listing l
        WHERE l.isAvailable = true
        AND (:area IS NULL OR LOWER(l.area) LIKE LOWER(CONCAT('%', :area, '%')))
        AND (:type IS NULL OR l.type = :type)
        AND (:minRent IS NULL OR l.rent >= :minRent)
        AND (:maxRent IS NULL OR l.rent <= :maxRent)
        AND (:search IS NULL OR LOWER(l.title) LIKE LOWER(CONCAT('%', :search, '%'))
             OR LOWER(l.area) LIKE LOWER(CONCAT('%', :search, '%')))
    """)
    List<Listing> searchListings(
            @Param("search") String search,
            @Param("area") String area,
            @Param("type") ListingType type,
            @Param("minRent") Double minRent,
            @Param("maxRent") Double maxRent
    );
}