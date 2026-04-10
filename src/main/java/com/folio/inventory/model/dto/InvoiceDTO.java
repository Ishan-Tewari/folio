package com.folio.inventory.model.dto;

import com.folio.inventory.model.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter @Setter @NoArgsConstructor
public class InvoiceDTO {

    private String customerName;
    private String customerPhone;
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @NotEmpty(message = "At least one line item required")
    @Valid
    private List<InvoiceLineItemDTO> lineItems;
}
