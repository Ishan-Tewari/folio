package com.folio.inventory.service.strategy;

import com.folio.inventory.model.entity.Item;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DiscountPricingStrategy implements PricingStrategy {

    private final double discountPercent;

    public DiscountPricingStrategy(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    @Override
    public BigDecimal calculatePrice(Item item, int quantity) {
        BigDecimal lineTotal = item.getPrice().multiply(BigDecimal.valueOf(quantity));
        BigDecimal discount = lineTotal.multiply(BigDecimal.valueOf(discountPercent / 100));
        return lineTotal.subtract(discount).setScale(2, RoundingMode.HALF_UP);
    }
}
