package com.SLIIT.apartment_sales_system.strategy;

import com.SLIIT.apartment_sales_system.modal.Property;

import java.math.BigDecimal;

public interface PricingStrategy {
    /**
     * Calculate final payable amount based on property and requested amount (e.g., deposit).
     * @param property the property being booked/sold
     * @param requestedAmount the amount provided in request (could be deposit)
     * @return final payable amount
     */
    BigDecimal calculate(Property property, BigDecimal requestedAmount);
}
