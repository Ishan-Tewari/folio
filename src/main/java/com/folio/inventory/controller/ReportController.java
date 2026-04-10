package com.folio.inventory.controller;

import com.folio.inventory.service.interfaces.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("activePage", "reports");
        return "reports/index";
    }

    @GetMapping("/low-stock")
    public String lowStock(Model model) {
        model.addAttribute("items", reportService.getLowStockReport());
        model.addAttribute("activePage", "reports");
        return "reports/low-stock";
    }

    @GetMapping("/sales")
    public String sales(Model model,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        var salesData = reportService.getSalesReport(from, to);
        BigDecimal totalRevenue = salesData.stream()
                .map(s -> s.getRevenue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("salesData", salesData);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("activePage", "reports");
        return "reports/sales";
    }

    @GetMapping("/valuation")
    public String valuation(Model model) {
        var items = reportService.getInventoryValuationReport();
        BigDecimal totalValue = items.stream()
                .map(v -> v.getStockValue())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("items", items);
        model.addAttribute("totalValue", totalValue);
        model.addAttribute("activePage", "reports");
        return "reports/valuation";
    }
}
