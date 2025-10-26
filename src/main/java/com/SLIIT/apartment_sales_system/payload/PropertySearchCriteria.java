package com.SLIIT.apartment_sales_system.payload;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PropertySearchCriteria {

    // General Search (e.g., search by title, description, or address)
    private String searchText;

    // Price Range
    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    // Numerical Filters
    private Integer bedrooms;
    private Integer bathrooms;
    private Double minSquareFootage;

    // Location/Type Filters
    private String locationAddress; // Search by part of the address

    // Status Filter (useful for Admin/Sellers, but we default to AVAILABLE for Buyers)
    // private String status;
}
