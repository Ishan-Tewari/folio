package com.folio.inventory.repository;

import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.enums.ItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    @Query("SELECT i FROM Item i WHERE i.active = true AND i.quantity <= i.lowStockThreshold")
    List<Item> findLowStockItems();

    @Query("SELECT i FROM Item i WHERE i.active = true AND LOWER(i.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Item> searchByName(String query, Pageable pageable);

    long countByActiveTrue();
}
