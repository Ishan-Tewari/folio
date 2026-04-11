package com.folio.inventory.service.impl;

import com.folio.inventory.model.dto.ReplenishmentOrderDTO;
import com.folio.inventory.model.entity.ReplenishmentOrder;
import com.folio.inventory.model.entity.User;
import com.folio.inventory.model.enums.ReplenishmentStatus;
import com.folio.inventory.repository.ReplenishmentOrderRepository;
import com.folio.inventory.repository.UserRepository;
import com.folio.inventory.service.interfaces.ItemService;
import com.folio.inventory.service.interfaces.ReplenishmentService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReplenishmentServiceImpl implements ReplenishmentService {

    private final ReplenishmentOrderRepository repository;
    private final UserRepository userRepository;
    private final ItemService itemService;

    @Override
    public ReplenishmentOrder createOrder(ReplenishmentOrderDTO dto, String createdByUsername) {
        ReplenishmentOrder order = new ReplenishmentOrder();
        order.setItem(itemService.getById(dto.getItemId()));
        order.setQuantityOrdered(dto.getQuantityOrdered());
        order.setSupplierName(dto.getSupplierName());
        order.setNotes(dto.getNotes());
        if (dto.getExpectedDeliveryDate() != null) {
            order.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        }
        User creator = userRepository.findByUsername(createdByUsername)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("User not found: " + createdByUsername));
        order.setCreatedBy(creator);
        return repository.save(order);
    }

    @Override
    public ReplenishmentOrder updateStatus(Long id, ReplenishmentStatus newStatus) {
        ReplenishmentOrder order = getById(id);
        ReplenishmentStatus currentStatus = order.getStatus();

        if (currentStatus == ReplenishmentStatus.DELIVERED || currentStatus == ReplenishmentStatus.CANCELLED) {
            throw new IllegalStateException(
                "Cannot change status of a " + currentStatus + " replenishment order.");
        }
        if (newStatus == ReplenishmentStatus.PENDING && currentStatus != ReplenishmentStatus.PENDING) {
            throw new IllegalStateException("Cannot revert replenishment order back to PENDING.");
        }

        order.setStatus(newStatus);
        if (newStatus == ReplenishmentStatus.DELIVERED) {
            order.setActualDeliveryDate(LocalDate.now());
            itemService.adjustStock(order.getItem().getId(), order.getQuantityOrdered());
        }
        return repository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReplenishmentOrder> getActiveOrders() {
        return repository.findActiveOrders();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReplenishmentOrder> getOrdersByItem(Long itemId) {
        return repository.findByItemId(itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReplenishmentOrder> list(ReplenishmentStatus status, Pageable pageable) {
        if (status != null) {
            return repository.findByStatus(status, pageable);
        }
        return repository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public ReplenishmentOrder getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Replenishment order not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public long countPending() {
        return repository.countPendingOrders();
    }
}
