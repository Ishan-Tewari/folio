package com.folio.inventory.controller;

import com.folio.inventory.service.interfaces.InvoiceService;
import com.folio.inventory.service.interfaces.ItemService;
import com.folio.inventory.service.interfaces.ReplenishmentService;
import com.folio.inventory.service.observer.LowStockListener;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final ItemService itemService;
    private final InvoiceService invoiceService;
    private final LowStockListener lowStockListener;
    private final ReplenishmentService replenishmentService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalItems", itemService.countActive());
        model.addAttribute("lowStockCount", itemService.getLowStockItems().size());
        model.addAttribute("todaySales", invoiceService.sumTodaySales());
        model.addAttribute("pendingReplenishments", replenishmentService.countPending());
        model.addAttribute("recentInvoices", invoiceService.getRecentInvoices(5));
        model.addAttribute("lowStockAlerts", lowStockListener.getAlerts());
        return "dashboard/index";
    }
}
