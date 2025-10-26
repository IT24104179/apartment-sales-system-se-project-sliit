package com.SLIIT.apartment_sales_system.strategy;

import com.SLIIT.apartment_sales_system.modal.Property;

import java.math.BigDecimal;

public class PricingContext {
    public enum StrategyType { FIXED, DISCOUNT }

    public static PricingStrategy resolve(String strategy) {
        if (strategy == null) return new FixedPriceStrategy();
        try {
            StrategyType st = StrategyType.valueOf(strategy.toUpperCase());
            switch (st) {
                case DISCOUNT: return new DiscountStrategy();
                case FIXED:
                default: return new FixedPriceStrategy();
            }
        } catch (Exception e) {
            return new FixedPriceStrategy();
        }
    }

    public static BigDecimal apply(String strategy, Property property, BigDecimal requestedAmount) {
        PricingStrategy s = resolve(strategy);
        return s.calculate(property, requestedAmount);
    }
}
