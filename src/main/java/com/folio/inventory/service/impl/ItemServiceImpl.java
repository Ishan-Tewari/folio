package com.folio.inventory.service.impl;

import com.folio.inventory.exception.InsufficientStockException;
import com.folio.inventory.exception.ItemNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import com.folio.inventory.model.dto.ItemDTO;
import com.folio.inventory.model.entity.Book;
import com.folio.inventory.model.entity.Category;
import com.folio.inventory.model.entity.Gift;
import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.entity.Shelf;
import com.folio.inventory.model.entity.Stationery;
import com.folio.inventory.model.enums.ItemType;
import com.folio.inventory.repository.CategoryRepository;
import com.folio.inventory.repository.ItemRepository;
import com.folio.inventory.repository.ShelfRepository;
import com.folio.inventory.service.factory.ItemFactory;
import com.folio.inventory.service.interfaces.ItemService;
import com.folio.inventory.service.observer.InventoryEventPublisher;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final ShelfRepository shelfRepository;
    private final ItemFactory itemFactory;
    private final InventoryEventPublisher eventPublisher;

    @Override
    public Item addItem(ItemDTO dto) {
        Item item = itemFactory.createItem(dto.getItemType(), dto);
        assignRelations(item, dto);
        return itemRepository.save(item);
    }

    @Override
    public Item updateItem(Long id, ItemDTO dto) {
        Item existing = getById(id);

        if (existing.getItemType() != dto.getItemType()) {
            throw new IllegalArgumentException(
                "Cannot change item type from " + existing.getItemType() + " to " + dto.getItemType());
        }

        itemFactory.applyCommonFields(existing, dto);

        if (existing instanceof Book book) {
            book.setAuthor(dto.getAuthor());
            book.setIsbn(dto.getIsbn());
            book.setPublisher(dto.getPublisher());
            book.setPublicationYear(dto.getPublicationYear());
        } else if (existing instanceof Stationery s) {
            s.setBrand(dto.getBrand());
        } else if (existing instanceof Gift g) {
            g.setOccasion(dto.getOccasion());
        }

        assignRelations(existing, dto);
        return itemRepository.save(existing);
    }

    @Override
    public void deactivateItem(Long id) {
        Item item = getById(id);
        item.setActive(false);
        itemRepository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public Item getById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Item> search(String query, ItemType type, Long categoryId, Pageable pageable) {
        Specification<Item> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("active")));
            if (query != null && !query.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + query.toLowerCase() + "%"));
            }
            if (type != null) {
                Class<?> targetClass = switch (type) {
                    case BOOK -> com.folio.inventory.model.entity.Book.class;
                    case STATIONERY -> com.folio.inventory.model.entity.Stationery.class;
                    case GIFT -> com.folio.inventory.model.entity.Gift.class;
                };
                predicates.add(cb.equal(root.type(), targetClass));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return itemRepository.findAll(spec, pageable);
    }

    @Override
    public void adjustStock(Long itemId, int quantityDelta) {
        Item item = getById(itemId);
        int oldQty = item.getQuantity();
        int newQty = oldQty + quantityDelta;
        if (newQty < 0) {
            throw new InsufficientStockException(item.getName(), oldQty, -quantityDelta);
        }
        item.setQuantity(newQty);
        itemRepository.save(item);
        eventPublisher.publishStockChange(item, oldQty, newQty);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> getLowStockItems() {
        return itemRepository.findLowStockItems();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> getActiveItems() {
        return itemRepository.findByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActive() {
        return itemRepository.countByActiveTrue();
    }

    private void assignRelations(Item item, ItemDTO dto) {
        if (dto.getCategoryId() != null) {
            Category cat = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new EntityNotFoundException("Category not found: " + dto.getCategoryId()));
            item.setCategory(cat);
        }
        if (dto.getShelfId() != null) {
            Shelf shelf = shelfRepository.findById(dto.getShelfId())
                    .orElseThrow(() -> new EntityNotFoundException("Shelf not found: " + dto.getShelfId()));
            long itemsOnShelf = itemRepository.countByShelfIdAndActiveTrue(shelf.getId());
            if (itemsOnShelf >= shelf.getCapacity()) {
                throw new IllegalStateException(
                    "Shelf " + shelf.getCode() + " is at full capacity (" + shelf.getCapacity() + ").");
            }
            item.setShelf(shelf);
        }
    }
}
