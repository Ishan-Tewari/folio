package com.folio.inventory.service.factory;

import com.folio.inventory.model.dto.ItemDTO;
import com.folio.inventory.model.entity.Book;
import com.folio.inventory.model.entity.Gift;
import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.entity.Stationery;
import com.folio.inventory.model.enums.ItemType;
import org.springframework.stereotype.Component;

@Component
public class ItemFactory {

    public Item createItem(ItemType type, ItemDTO dto) {
        Item item = switch (type) {
            case BOOK -> {
                Book book = new Book();
                book.setAuthor(dto.getAuthor());
                book.setIsbn(dto.getIsbn());
                book.setPublisher(dto.getPublisher());
                book.setPublicationYear(dto.getPublicationYear());
                yield book;
            }
            case STATIONERY -> {
                Stationery s = new Stationery();
                s.setBrand(dto.getBrand());
                yield s;
            }
            case GIFT -> {
                Gift g = new Gift();
                g.setOccasion(dto.getOccasion());
                yield g;
            }
        };
        applyCommonFields(item, dto);
        return item;
    }

    public void applyCommonFields(Item item, ItemDTO dto) {
        item.setName(dto.getName());
        item.setPrice(dto.getPrice());
        item.setQuantity(dto.getQuantity());
        item.setLowStockThreshold(dto.getLowStockThreshold());
    }
}
