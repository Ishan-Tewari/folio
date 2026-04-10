package com.folio.inventory.service.interfaces;

import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.entity.Shelf;

import java.util.List;

public interface ShelfService {
    Shelf create(String code, String locationDescription, int capacity);
    Shelf update(Long id, String code, String locationDescription, int capacity);
    List<Shelf> listAll();
    Shelf getById(Long id);
    List<Item> getItemsOnShelf(Long shelfId);
}
