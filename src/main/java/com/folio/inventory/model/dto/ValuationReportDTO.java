package com.folio.inventory.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ValuationReportDTO {
    private Long itemId;
    private String itemName;
    private String itemType;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal stockValue;
}
