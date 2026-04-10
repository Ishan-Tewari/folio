package com.folio.inventory.service.observer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class LowStockListener {

    private final List<String> alerts = Collections.synchronizedList(new ArrayList<>());

    @EventListener
    public void onLowStock(InventoryEvent event) {
        if (event.getEventType() != InventoryEvent.EventType.LOW_STOCK_ALERT) return;
        String msg = "LOW STOCK: " + event.getItem().getName()
                + " — qty=" + event.getNewQuantity()
                + " (threshold=" + event.getItem().getLowStockThreshold() + ")";
        log.warn(msg);
        alerts.removeIf(a -> a.contains(event.getItem().getName()));
        alerts.add(0, msg);
        if (alerts.size() > 20) alerts.subList(20, alerts.size()).clear();
    }

    public List<String> getAlerts() {
        return Collections.unmodifiableList(alerts);
    }
}
