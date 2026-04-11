package com.folio.inventory.service.interfaces;

import com.folio.inventory.model.dto.ItemDTO;
import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.enums.ItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ItemService {
    Item addItem(ItemDTO dto);
    Item updateItem(Long id, ItemDTO dto);
    void deactivateItem(Long id);
    Item getById(Long id);
    Page<Item> search(String query, ItemType type, Long categoryId, Pageable pageable);
    void adjustStock(Long itemId, int quantityDelta);
    List<Item> getLowStockItems();
    List<Item> getActiveItems();
    long countActive();
}
