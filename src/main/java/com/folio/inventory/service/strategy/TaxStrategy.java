package com.folio.inventory.service.strategy;

import com.folio.inventory.model.entity.Item;

import java.math.BigDecimal;

public interface TaxStrategy {
    BigDecimal calculateTax(BigDecimal subtotal, Item item);
    String getTaxDescription();
}
