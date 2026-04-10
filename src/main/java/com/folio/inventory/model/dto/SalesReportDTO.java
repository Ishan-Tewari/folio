package com.folio.inventory.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class SalesReportDTO {
    private Long itemId;
    private String itemName;
    private String itemType;
    private long unitsSold;
    private BigDecimal revenue;
}
