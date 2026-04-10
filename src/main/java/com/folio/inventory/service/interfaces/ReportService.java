package com.folio.inventory.service.interfaces;

import com.folio.inventory.model.dto.LowStockReportDTO;
import com.folio.inventory.model.dto.SalesReportDTO;
import com.folio.inventory.model.dto.ValuationReportDTO;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    List<LowStockReportDTO> getLowStockReport();
    List<SalesReportDTO> getSalesReport(LocalDate from, LocalDate to);
    List<ValuationReportDTO> getInventoryValuationReport();
}
