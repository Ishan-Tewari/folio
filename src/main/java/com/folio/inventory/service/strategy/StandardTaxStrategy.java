package com.folio.inventory.service.strategy;

import com.folio.inventory.model.entity.Item;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class StandardTaxStrategy implements TaxStrategy {

    private static final BigDecimal GST_RATE = new BigDecimal("0.18");

    @Override
    public BigDecimal calculateTax(BigDecimal subtotal, Item item) {
        return subtotal.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getTaxDescription() {
        return "GST 18%";
    }
}
