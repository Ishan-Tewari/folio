package com.folio.inventory;

import com.folio.inventory.exception.InsufficientStockException;
import com.folio.inventory.exception.ItemNotFoundException;
import com.folio.inventory.model.dto.ItemDTO;
import com.folio.inventory.model.entity.Book;
import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.enums.ItemType;
import com.folio.inventory.repository.CategoryRepository;
import com.folio.inventory.repository.ItemRepository;
import com.folio.inventory.repository.ShelfRepository;
import com.folio.inventory.service.factory.ItemFactory;
import com.folio.inventory.service.impl.ItemServiceImpl;
import com.folio.inventory.service.observer.InventoryEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock ItemRepository itemRepository;
    @Mock CategoryRepository categoryRepository;
    @Mock ShelfRepository shelfRepository;
    @Mock ItemFactory itemFactory;
    @Mock InventoryEventPublisher eventPublisher;

    @InjectMocks ItemServiceImpl itemService;

    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new Book();
        sampleBook.setName("Test Book");
        sampleBook.setPrice(new BigDecimal("100.00"));
        sampleBook.setQuantity(20);
        sampleBook.setLowStockThreshold(5);
    }

    @Test
    void addItem_shouldDelegateToFactoryAndSave() {
        ItemDTO dto = new ItemDTO();
        dto.setItemType(ItemType.BOOK);
        dto.setName("Test Book");
        dto.setPrice(new BigDecimal("100.00"));
        dto.setQuantity(20);

        when(itemFactory.createItem(ItemType.BOOK, dto)).thenReturn(sampleBook);
        when(itemRepository.save(any())).thenReturn(sampleBook);

        Item result = itemService.addItem(dto);

        assertThat(result).isEqualTo(sampleBook);
        verify(itemFactory).createItem(ItemType.BOOK, dto);
        verify(itemRepository).save(sampleBook);
    }

    @Test
    void getById_whenNotFound_shouldThrow() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> itemService.getById(99L))
                .isInstanceOf(ItemNotFoundException.class);
    }

    @Test
    void adjustStock_shouldDecreaseQuantityAndPublishEvent() {
        // Manually set an ID via reflection workaround with spy
        when(itemRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(itemRepository.save(any())).thenReturn(sampleBook);

        itemService.adjustStock(1L, -5);

        assertThat(sampleBook.getQuantity()).isEqualTo(15);
        verify(eventPublisher).publishStockChange(sampleBook, 20, 15);
    }

    @Test
    void adjustStock_whenInsufficientStock_shouldThrow() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        assertThatThrownBy(() -> itemService.adjustStock(1L, -100))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Test Book");
    }

    @Test
    void deactivateItem_shouldSetActiveFalse() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(itemRepository.save(any())).thenReturn(sampleBook);

        itemService.deactivateItem(1L);

        assertThat(sampleBook.isActive()).isFalse();
        verify(itemRepository).save(sampleBook);
    }
}
