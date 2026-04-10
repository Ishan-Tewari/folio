package com.folio.inventory.service.report;

import com.folio.inventory.model.dto.ValuationReportDTO;
import com.folio.inventory.model.entity.Item;
import com.folio.inventory.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class InventoryValuationReportGenerator extends AbstractReportGenerator<ValuationReportDTO> {

    private final ItemRepository itemRepository;

    @Override
    protected List<ValuationReportDTO> fetchData(LocalDate from, LocalDate to) {
        return itemRepository.findAll().stream()
                .filter(Item::isActive)
                .map(item -> new ValuationReportDTO(
                        item.getId(),
                        item.getName(),
                        item.getItemType().name(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                ))
                .sorted((a, b) -> b.getStockValue().compareTo(a.getStockValue()))
                .toList();
    }
}
