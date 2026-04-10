package com.folio.inventory.service.observer;

import com.folio.inventory.model.entity.Item;
import org.springframework.context.ApplicationEvent;

public class InventoryEvent extends ApplicationEvent {

    public enum EventType {
        STOCK_DECREASED, STOCK_INCREASED, LOW_STOCK_ALERT, ITEM_CREATED, ITEM_UPDATED
    }

    private final Item item;
    private final int previousQuantity;
    private final int newQuantity;
    private final EventType eventType;

    public InventoryEvent(Object source, Item item, int previousQuantity, int newQuantity, EventType eventType) {
        super(source);
        this.item = item;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.eventType = eventType;
    }

    public Item getItem() { return item; }
    public int getPreviousQuantity() { return previousQuantity; }
    public int getNewQuantity() { return newQuantity; }
    public EventType getEventType() { return eventType; }
}
