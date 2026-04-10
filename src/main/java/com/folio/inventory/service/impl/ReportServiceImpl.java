package com.folio.inventory.service.impl;

import com.folio.inventory.model.dto.LowStockReportDTO;
import com.folio.inventory.model.dto.SalesReportDTO;
import com.folio.inventory.model.dto.ValuationReportDTO;
import com.folio.inventory.service.interfaces.ReportService;
import com.folio.inventory.service.report.InventoryValuationReportGenerator;
import com.folio.inventory.service.report.LowStockReportGenerator;
import com.folio.inventory.service.report.SalesReportGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final LowStockReportGenerator lowStockReportGenerator;
    private final SalesReportGenerator salesReportGenerator;
    private final InventoryValuationReportGenerator valuationReportGenerator;

    @Override
    public List<LowStockReportDTO> getLowStockReport() {
        return lowStockReportGenerator.generate(null, null);
    }

    @Override
    public List<SalesReportDTO> getSalesReport(LocalDate from, LocalDate to) {
        return salesReportGenerator.generate(from, to);
    }

    @Override
    public List<ValuationReportDTO> getInventoryValuationReport() {
        return valuationReportGenerator.generate(null, null);
    }
}
