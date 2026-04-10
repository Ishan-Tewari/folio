package com.folio.inventory.service.observer;

import com.folio.inventory.model.entity.Item;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryEventPublisher {

    private final ApplicationEventPublisher publisher;

    public void publishStockChange(Item item, int oldQty, int newQty) {
        InventoryEvent.EventType type = newQty > oldQty
                ? InventoryEvent.EventType.STOCK_INCREASED
                : InventoryEvent.EventType.STOCK_DECREASED;

        publisher.publishEvent(new InventoryEvent(this, item, oldQty, newQty, type));

        if (newQty <= item.getLowStockThreshold()) {
            publisher.publishEvent(new InventoryEvent(this, item, oldQty, newQty, InventoryEvent.EventType.LOW_STOCK_ALERT));
        }
    }
}
