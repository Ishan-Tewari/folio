package com.folio.inventory.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor
public class ReplenishmentOrderDTO {

    @NotNull(message = "Item is required")
    private Long itemId;

    @NotNull
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantityOrdered;

    private String supplierName;
    private String notes;
    private LocalDate expectedDeliveryDate;
}
