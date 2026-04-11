package com.folio.inventory.service.report;

import com.folio.inventory.model.dto.SalesReportDTO;
import com.folio.inventory.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SalesReportGenerator extends AbstractReportGenerator<SalesReportDTO> {

    private final EntityManager em;

    @Override
    protected List<SalesReportDTO> fetchData(LocalDate from, LocalDate to) {
        LocalDateTime start = (from != null ? from : LocalDate.now().minusMonths(1)).atStartOfDay();
        LocalDateTime end = (to != null ? to : LocalDate.now()).atTime(java.time.LocalTime.MAX);

        String jpql = """
            SELECT li.item.id, li.itemNameSnapshot, TYPE(li.item),
                   SUM(li.quantity), SUM(li.lineTotal)
            FROM InvoiceLineItem li
            WHERE li.invoice.createdAt BETWEEN :start AND :end
              AND li.item IS NOT NULL
            GROUP BY li.item.id, li.itemNameSnapshot, TYPE(li.item)
            ORDER BY SUM(li.lineTotal) DESC
            """;

        List<Object[]> rows = em.createQuery(jpql, Object[].class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();

        return rows.stream().map(r -> new SalesReportDTO(
                ((Number) r[0]).longValue(),
                (String) r[1],
                ((Class<?>) r[2]).getSimpleName(),
                ((Number) r[3]).longValue(),
                (BigDecimal) r[4]
        )).toList();
    }
}
