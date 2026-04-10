package com.folio.inventory.model.entity;

import com.folio.inventory.model.enums.ItemType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("STATIONERY")
@Getter @Setter @NoArgsConstructor
public class Stationery extends Item {

    @Column(length = 100)
    private String brand;

    @Override
    public ItemType getItemType() {
        return ItemType.STATIONERY;
    }
}
