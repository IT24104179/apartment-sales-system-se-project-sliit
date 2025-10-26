package com.SLIIT.apartment_sales_system.payload;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {
    private Long propertyId;
    private BigDecimal amount; // The amount to pay (e.g., a deposit)
    private String paymentMethodToken; // Mock token representing a successful/failed payment

    // Optional: pricing strategy to apply (e.g., "FIXED", "DISCOUNT")
    private String pricingStrategy;
}