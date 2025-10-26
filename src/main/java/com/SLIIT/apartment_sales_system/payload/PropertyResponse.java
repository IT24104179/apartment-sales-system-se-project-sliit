package com.SLIIT.apartment_sales_system.payload;

import com.SLIIT.apartment_sales_system.modal.Property;
import com.SLIIT.apartment_sales_system.modal.PropertyStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PropertyResponse {

    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String locationAddress;
    private int bedrooms;
    private int bathrooms;
    private double squareFootage;
    private String mainImageUrl;
    private List<String> imageUrls;
    private PropertyStatus status;
    private LocalDateTime datePosted;

    // Only include essential details for the lister (Agent/Seller)
    private Long listedById;
    private String listedByEmail;

    // Static method to map Entity to DTO
    public static PropertyResponse fromEntity(Property property) {
        PropertyResponse response = new PropertyResponse();
        response.setId(property.getId());
        response.setTitle(property.getTitle());
        response.setDescription(property.getDescription());
        response.setPrice(property.getPrice());
        response.setLocationAddress(property.getLocationAddress());
        response.setBedrooms(property.getBedrooms());
        response.setBathrooms(property.getBathrooms());
        response.setSquareFootage(property.getSquareFootage());
        response.setMainImageUrl(property.getMainImageUrl());
        response.setImageUrls(property.getImageUrls());
        response.setStatus(property.getStatus());
        response.setDatePosted(property.getDatePosted());

        // IMPORTANT: Access the User object to load it before the response is serialized
        // If the listedBy object is null (shouldn't happen with nullable=false), handle it safely
        if (property.getListedBy() != null) {
            response.setListedById(property.getListedBy().getId());
            response.setListedByEmail(property.getListedBy().getEmail());
        }

        return response;
    }
}