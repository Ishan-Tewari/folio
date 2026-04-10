package com.folio.inventory.model.entity;

import com.folio.inventory.model.enums.ItemType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("GIFT")
@Getter @Setter @NoArgsConstructor
public class Gift extends Item {

    @Column(length = 100)
    private String occasion;

    @Override
    public ItemType getItemType() {
        return ItemType.GIFT;
    }
}
