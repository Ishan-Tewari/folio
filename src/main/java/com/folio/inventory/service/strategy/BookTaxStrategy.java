package com.folio.inventory.service.strategy;

import com.folio.inventory.model.entity.Item;

import java.math.BigDecimal;

public class BookTaxStrategy implements TaxStrategy {

    @Override
    public BigDecimal calculateTax(BigDecimal subtotal, Item item) {
        return BigDecimal.ZERO;
    }

    @Override
    public String getTaxDescription() {
        return "Tax-exempt (Books)";
    }
}
