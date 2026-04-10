package com.folio.inventory.controller;

import com.folio.inventory.repository.InvoiceRepository;
import com.folio.inventory.service.interfaces.ItemService;
import com.folio.inventory.service.interfaces.ReplenishmentService;
import com.folio.inventory.service.observer.LowStockListener;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final ItemService itemService;
    private final LowStockListener lowStockListener;
    private final InvoiceRepository invoiceRepository;
    private final ReplenishmentService replenishmentService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalItems", itemService.countActive());
        model.addAttribute("lowStockCount", itemService.getLowStockItems().size());
        model.addAttribute("todaySales", invoiceRepository.sumTodaySales(LocalDate.now().atStartOfDay()));
        model.addAttribute("pendingReplenishments", replenishmentService.countPending());
        model.addAttribute("recentInvoices", invoiceRepository.findTop5ByOrderByCreatedAtDesc());
        model.addAttribute("lowStockAlerts", lowStockListener.getAlerts());
        return "dashboard/index";
    }
}
