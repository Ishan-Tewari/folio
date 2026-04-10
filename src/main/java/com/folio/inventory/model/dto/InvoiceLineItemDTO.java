package com.folio.inventory.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class InvoiceLineItemDTO {

    @NotNull
    private Long itemId;

    @NotNull
    @Min(1)
    private Integer quantity;
}
