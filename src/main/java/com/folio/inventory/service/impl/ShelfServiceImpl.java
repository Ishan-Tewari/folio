package com.folio.inventory.service.impl;

import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.entity.Shelf;
import com.folio.inventory.repository.ItemRepository;
import com.folio.inventory.repository.ShelfRepository;
import com.folio.inventory.service.interfaces.ShelfService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShelfServiceImpl implements ShelfService {

    private final ShelfRepository shelfRepository;
    private final ItemRepository itemRepository;

    @Override
    public Shelf create(String code, String locationDescription, int capacity) {
        Shelf shelf = new Shelf();
        shelf.setCode(code);
        shelf.setLocationDescription(locationDescription);
        shelf.setCapacity(capacity);
        return shelfRepository.save(shelf);
    }

    @Override
    public Shelf update(Long id, String code, String locationDescription, int capacity) {
        Shelf shelf = getById(id);
        shelf.setCode(code);
        shelf.setLocationDescription(locationDescription);
        shelf.setCapacity(capacity);
        return shelfRepository.save(shelf);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Shelf> listAll() {
        return shelfRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Shelf getById(Long id) {
        return shelfRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shelf not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Item> getItemsOnShelf(Long shelfId) {
        Specification<Item> spec = (root, cq, cb) ->
                cb.and(
                    cb.isTrue(root.get("active")),
                    cb.equal(root.get("shelf").get("id"), shelfId)
                );
        return itemRepository.findAll(spec);
    }
}
