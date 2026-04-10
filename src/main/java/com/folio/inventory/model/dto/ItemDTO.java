package com.folio.inventory.model.dto;

import com.folio.inventory.model.enums.ItemType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor
public class ItemDTO {

    @NotBlank(message = "Name is required")
    @Size(max = 200)
    private String name;

    @NotNull(message = "Item type is required")
    private ItemType itemType;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be positive")
    private BigDecimal price;

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;

    @Min(value = 0)
    private int lowStockThreshold = 10;

    private Long categoryId;
    private Long shelfId;

    // Book fields
    private String author;
    private String isbn;
    private String publisher;
    private Integer publicationYear;

    // Stationery fields
    private String brand;

    // Gift fields
    private String occasion;
}
