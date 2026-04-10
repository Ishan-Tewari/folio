package com.folio.inventory.service.observer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AuditLogListener {

    @EventListener
    public void onInventoryEvent(InventoryEvent event) {
        log.info("[AUDIT] {} — item='{}' id={} prevQty={} newQty={}",
                event.getEventType(),
                event.getItem().getName(),
                event.getItem().getId(),
                event.getPreviousQuantity(),
                event.getNewQuantity());
    }
}
