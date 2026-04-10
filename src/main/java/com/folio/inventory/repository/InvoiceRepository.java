package com.folio.inventory.repository;

import com.folio.inventory.model.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    Page<Invoice> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime from, LocalDateTime to, Pageable pageable);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.createdAt >= :startOfDay")
    long countTodayInvoices(LocalDateTime startOfDay);

    List<Invoice> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i WHERE i.createdAt >= :startOfDay")
    java.math.BigDecimal sumTodaySales(LocalDateTime startOfDay);
}
