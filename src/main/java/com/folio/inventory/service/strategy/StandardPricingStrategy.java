package com.folio.inventory.service.strategy;

import com.folio.inventory.model.entity.Item;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StandardPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculatePrice(Item item, int quantity) {
        return item.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
