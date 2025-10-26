package com.SLIIT.apartment_sales_system.modal;

public enum BookingStatus {
    PENDING,        // Buyer made the request
    CONFIRMED,      // Agent/Seller confirmed the time
    RESCHEDULED,    // Agent/Seller proposed a new time
    CANCELLED_BY_BUYER,
    CANCELLED_BY_AGENT,
    COMPLETED       // Viewing took place
}