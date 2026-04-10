package com.folio.inventory.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String itemName, int available, int requested) {
        super("Insufficient stock for '" + itemName + "': available=" + available + ", requested=" + requested);
    }
}
