package com.folio.inventory.service.interfaces;

import com.folio.inventory.model.dto.InvoiceDTO;
import com.folio.inventory.model.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface InvoiceService {
    Invoice createInvoice(InvoiceDTO dto, String createdByUsername);
    Invoice getById(Long id);
    Page<Invoice> list(LocalDate from, LocalDate to, Pageable pageable);
    byte[] generatePdf(Long invoiceId);
    long countTodaySales();
    java.math.BigDecimal sumTodaySales();
    List<Invoice> getRecentInvoices(int limit);
}
