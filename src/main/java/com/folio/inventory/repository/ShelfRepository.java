package com.folio.inventory.repository;

import com.folio.inventory.model.entity.Shelf;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShelfRepository extends JpaRepository<Shelf, Long> {
    Optional<Shelf> findByCode(String code);
    boolean existsByCode(String code);
}
