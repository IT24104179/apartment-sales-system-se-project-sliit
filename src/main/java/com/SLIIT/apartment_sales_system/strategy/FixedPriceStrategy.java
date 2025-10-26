package com.SLIIT.apartment_sales_system.strategy;

import com.SLIIT.apartment_sales_system.modal.Property;

import java.math.BigDecimal;

public class FixedPriceStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculate(Property property, BigDecimal requestedAmount) {
        // No change: pay exactly the requested amount
        return requestedAmount;
    }
}
