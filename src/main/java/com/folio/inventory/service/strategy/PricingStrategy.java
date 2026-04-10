package com.folio.inventory.service.strategy;

import com.folio.inventory.model.entity.Item;

import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculatePrice(Item item, int quantity);
}
