package com.folio.inventory.repository;

import com.folio.inventory.model.entity.ReplenishmentOrder;
import com.folio.inventory.model.enums.ReplenishmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ReplenishmentOrderRepository extends JpaRepository<ReplenishmentOrder, Long> {

    Page<ReplenishmentOrder> findByStatus(ReplenishmentStatus status, Pageable pageable);

    Page<ReplenishmentOrder> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<ReplenishmentOrder> findByItemId(Long itemId);

    @Query("SELECT r FROM ReplenishmentOrder r WHERE r.status NOT IN ('DELIVERED', 'CANCELLED')")
    List<ReplenishmentOrder> findActiveOrders();

    @Query("SELECT COUNT(r) FROM ReplenishmentOrder r WHERE r.status IN ('PENDING', 'ORDERED', 'IN_TRANSIT')")
    long countPendingOrders();

    @Query("SELECT r FROM ReplenishmentOrder r WHERE r.expectedDeliveryDate < :today AND r.status NOT IN ('DELIVERED', 'CANCELLED')")
    List<ReplenishmentOrder> findOverdueOrders(LocalDate today);
}
