package com.SLIIT.apartment_sales_system.strategy;

import com.SLIIT.apartment_sales_system.modal.Property;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DiscountStrategy implements PricingStrategy {
    private final BigDecimal discountRate; // e.g., 0.10 for 10% discount

    public DiscountStrategy() {
        this.discountRate = new BigDecimal("0.10"); // default 10% discount
    }

    public DiscountStrategy(BigDecimal discountRate) {
        this.discountRate = discountRate;
    }

    @Override
    public BigDecimal calculate(Property property, BigDecimal requestedAmount) {
        if (requestedAmount == null) return BigDecimal.ZERO;
        BigDecimal discount = requestedAmount.multiply(discountRate);
        return requestedAmount.subtract(discount).setScale(2, RoundingMode.HALF_UP);
    }
}
