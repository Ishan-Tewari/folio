package com.folio.inventory.service.interfaces;

import com.folio.inventory.model.dto.ReplenishmentOrderDTO;
import com.folio.inventory.model.entity.ReplenishmentOrder;
import com.folio.inventory.model.enums.ReplenishmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReplenishmentService {
    ReplenishmentOrder createOrder(ReplenishmentOrderDTO dto, String createdByUsername);
    ReplenishmentOrder updateStatus(Long id, ReplenishmentStatus newStatus);
    List<ReplenishmentOrder> getActiveOrders();
    List<ReplenishmentOrder> getOrdersByItem(Long itemId);
    Page<ReplenishmentOrder> list(ReplenishmentStatus status, Pageable pageable);
    ReplenishmentOrder getById(Long id);
    long countPending();
}
