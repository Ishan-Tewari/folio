package com.folio.inventory.service.report;

import com.folio.inventory.model.dto.LowStockReportDTO;
import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.enums.ReplenishmentStatus;
import com.folio.inventory.repository.ItemRepository;
import com.folio.inventory.repository.ReplenishmentOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LowStockReportGenerator extends AbstractReportGenerator<LowStockReportDTO> {

    private final ItemRepository itemRepository;
    private final ReplenishmentOrderRepository replenishmentRepository;

    @Override
    protected List<LowStockReportDTO> fetchData(LocalDate from, LocalDate to) {
        List<Item> lowStockItems = itemRepository.findLowStockItems();

        return lowStockItems.stream().map(item -> {
            var activeOrders = replenishmentRepository.findByItemId(item.getId()).stream()
                    .filter(o -> o.getStatus() != ReplenishmentStatus.DELIVERED
                              && o.getStatus() != ReplenishmentStatus.CANCELLED)
                    .findFirst();

            return new LowStockReportDTO(
                    item.getId(),
                    item.getName(),
                    item.getItemType().name(),
                    item.getQuantity(),
                    item.getLowStockThreshold(),
                    item.getLowStockThreshold() - item.getQuantity(),
                    activeOrders.isPresent(),
                    activeOrders.map(o -> o.getId()).orElse(null)
            );
        }).toList();
    }
}
