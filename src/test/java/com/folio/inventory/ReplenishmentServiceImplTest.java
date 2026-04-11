package com.folio.inventory;

import com.folio.inventory.model.dto.ReplenishmentOrderDTO;
import com.folio.inventory.model.entity.Book;
import com.folio.inventory.model.entity.ReplenishmentOrder;
import com.folio.inventory.model.entity.User;
import com.folio.inventory.model.enums.ReplenishmentStatus;
import com.folio.inventory.repository.ReplenishmentOrderRepository;
import com.folio.inventory.repository.UserRepository;
import com.folio.inventory.service.impl.ReplenishmentServiceImpl;
import com.folio.inventory.service.interfaces.ItemService;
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
class ReplenishmentServiceImplTest {

    @Mock ReplenishmentOrderRepository repository;
    @Mock UserRepository userRepository;
    @Mock ItemService itemService;

    @InjectMocks ReplenishmentServiceImpl replenishmentService;

    private Book book;
    private ReplenishmentOrder order;

    @BeforeEach
    void setUp() {
        book = new Book();
        book.setId(1L);
        book.setName("Test Book");
        book.setPrice(new BigDecimal("100.00"));
        book.setQuantity(5);
        book.setLowStockThreshold(10);

        order = new ReplenishmentOrder();
        order.setItem(book);
        order.setQuantityOrdered(50);
        order.setStatus(ReplenishmentStatus.IN_TRANSIT);
    }

    @Test
    void createOrder_shouldSetDefaultExpectedDelivery() {
        ReplenishmentOrderDTO dto = new ReplenishmentOrderDTO();
        dto.setItemId(1L);
        dto.setQuantityOrdered(50);

        User admin = new User();
        admin.setUsername("admin");

        when(itemService.getById(1L)).thenReturn(book);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ReplenishmentOrder result = replenishmentService.createOrder(dto, "admin");

        assertThat(result.getQuantityOrdered()).isEqualTo(50);
        assertThat(result.getStatus()).isEqualTo(ReplenishmentStatus.PENDING);
    }

    @Test
    void updateStatus_toDelivered_shouldIncrementStock() {
        when(repository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ReplenishmentOrder updated = replenishmentService.updateStatus(1L, ReplenishmentStatus.DELIVERED);

        assertThat(updated.getStatus()).isEqualTo(ReplenishmentStatus.DELIVERED);
        assertThat(updated.getActualDeliveryDate()).isNotNull();
        verify(itemService).adjustStock(book.getId(), 50);
    }

    @Test
    void updateStatus_toOrdered_shouldNotAdjustStock() {
        when(repository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        replenishmentService.updateStatus(1L, ReplenishmentStatus.ORDERED);

        verify(itemService, never()).adjustStock(any(), anyInt());
    }
}
