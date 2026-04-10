package com.folio.inventory.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LowStockReportDTO {
    private Long itemId;
    private String itemName;
    private String itemType;
    private int currentQty;
    private int threshold;
    private int deficit;
    private boolean hasActiveReplenishment;
    private Long replenishmentOrderId;
}
