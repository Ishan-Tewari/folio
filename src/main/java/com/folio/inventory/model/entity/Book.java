package com.folio.inventory.model.entity;

import com.folio.inventory.model.enums.ItemType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("BOOK")
@Getter @Setter @NoArgsConstructor
public class Book extends Item {

    @Column(length = 150)
    private String author;

    @Column(unique = true, length = 20)
    private String isbn;

    @Column(length = 150)
    private String publisher;

    @Column(name = "publication_year")
    private Integer publicationYear;

    @Override
    public ItemType getItemType() {
        return ItemType.BOOK;
    }
}
