package com.folio.inventory.service.impl;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.folio.inventory.exception.InsufficientStockException;
import com.folio.inventory.model.dto.InvoiceDTO;
import com.folio.inventory.model.dto.InvoiceLineItemDTO;
import com.folio.inventory.model.entity.Invoice;
import com.folio.inventory.model.entity.InvoiceLineItem;
import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.entity.User;
import com.folio.inventory.model.enums.ItemType;
import com.folio.inventory.repository.InvoiceRepository;
import com.folio.inventory.repository.UserRepository;
import com.folio.inventory.service.interfaces.InvoiceService;
import com.folio.inventory.service.interfaces.ItemService;
import com.folio.inventory.service.strategy.BookTaxStrategy;
import com.folio.inventory.service.strategy.StandardPricingStrategy;
import com.folio.inventory.service.strategy.StandardTaxStrategy;
import com.folio.inventory.service.strategy.TaxStrategy;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final ItemService itemService;
    private final StandardPricingStrategy pricingStrategy;

    private static final BookTaxStrategy BOOK_TAX = new BookTaxStrategy();
    private static final StandardTaxStrategy STANDARD_TAX = new StandardTaxStrategy();

    @Override
    public Invoice createInvoice(InvoiceDTO dto, String createdByUsername) {
        Invoice invoice = new Invoice();
        invoice.setCustomerName(dto.getCustomerName());
        invoice.setCustomerPhone(dto.getCustomerPhone());
        invoice.setPaymentMethod(dto.getPaymentMethod());

        User creator = userRepository.findByUsername(createdByUsername)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + createdByUsername));
        invoice.setCreatedBy(creator);

        BigDecimal totalTax = BigDecimal.ZERO;

        // Validate stock, decrement, and build line items in a single pass to avoid TOCTOU
        for (InvoiceLineItemDTO lineDto : dto.getLineItems()) {
            Item item = itemService.getById(lineDto.getItemId());
            if (item.getQuantity() < lineDto.getQuantity()) {
                throw new InsufficientStockException(item.getName(), item.getQuantity(), lineDto.getQuantity());
            }
            itemService.adjustStock(lineDto.getItemId(), -lineDto.getQuantity());

            BigDecimal lineTotal = pricingStrategy.calculatePrice(item, lineDto.getQuantity());
            TaxStrategy taxStrategy = item.getItemType() == ItemType.BOOK ? BOOK_TAX : STANDARD_TAX;
            BigDecimal lineTax = taxStrategy.calculateTax(lineTotal, item);
            totalTax = totalTax.add(lineTax);

            InvoiceLineItem lineItem = new InvoiceLineItem();
            lineItem.setItem(item);
            lineItem.setItemNameSnapshot(item.getName());
            lineItem.setQuantity(lineDto.getQuantity());
            lineItem.setUnitPrice(item.getPrice());
            lineItem.setLineTotal(lineTotal);
            invoice.addLineItem(lineItem);
        }

        invoice.setTaxAmount(totalTax);
        invoice.recalculateTotals();
        invoice.setInvoiceNumber(generateInvoiceNumber());

        try {
            return invoiceRepository.save(invoice);
        } catch (DataIntegrityViolationException e) {
            // Retry once on duplicate invoice number (concurrent creation)
            invoice.setInvoiceNumber(generateInvoiceNumber());
            return invoiceRepository.save(invoice);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Invoice getById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Invoice> list(LocalDate from, LocalDate to, Pageable pageable) {
        LocalDateTime start = (from != null ? from : LocalDate.now().minusMonths(1)).atStartOfDay();
        LocalDateTime end = (to != null ? to : LocalDate.now()).atTime(java.time.LocalTime.MAX);
        return invoiceRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end, pageable);
    }

    @Override
    public byte[] generatePdf(Long invoiceId) {
        Invoice invoice = getById(invoiceId);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        // Header
        document.add(new Paragraph("FOLIO")
                .setBold().setFontSize(18).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph("Tax Invoice")
                .setFontSize(12).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph("\n"));

        // Invoice meta
        document.add(new Paragraph("Invoice No: " + invoice.getInvoiceNumber()));
        document.add(new Paragraph("Date: " + invoice.getCreatedAt().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))));
        if (invoice.getCustomerName() != null && !invoice.getCustomerName().isBlank()) {
            document.add(new Paragraph("Customer: " + invoice.getCustomerName()));
        }
        if (invoice.getCustomerPhone() != null && !invoice.getCustomerPhone().isBlank()) {
            document.add(new Paragraph("Phone: " + invoice.getCustomerPhone()));
        }
        document.add(new Paragraph("Payment: " + invoice.getPaymentMethod()));
        document.add(new Paragraph("\n"));

        // Line items table
        float[] colWidths = {3, 1, 2, 2};
        Table table = new Table(UnitValue.createPercentArray(colWidths)).useAllAvailableWidth();

        // Header row
        for (String h : new String[]{"Item", "Qty", "Unit Price", "Line Total"}) {
            table.addHeaderCell(new Cell().add(new Paragraph(h).setBold())
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY));
        }

        for (InvoiceLineItem li : invoice.getLineItems()) {
            table.addCell(li.getItemNameSnapshot());
            table.addCell(String.valueOf(li.getQuantity()));
            table.addCell("₹" + li.getUnitPrice());
            table.addCell("₹" + li.getLineTotal());
        }
        document.add(table);
        document.add(new Paragraph("\n"));

        // Totals
        document.add(new Paragraph("Subtotal: ₹" + invoice.getSubtotal()).setTextAlignment(TextAlignment.RIGHT));
        document.add(new Paragraph("Tax: ₹" + invoice.getTaxAmount()).setTextAlignment(TextAlignment.RIGHT));
        document.add(new Paragraph("TOTAL: ₹" + invoice.getTotalAmount())
                .setBold().setFontSize(13).setTextAlignment(TextAlignment.RIGHT));

        document.close();
        return baos.toByteArray();
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.List<Invoice> getRecentInvoices(int limit) {
        return invoiceRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public long countTodaySales() {
        return invoiceRepository.countTodayInvoices(LocalDate.now().atStartOfDay());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal sumTodaySales() {
        return invoiceRepository.sumTodaySales(LocalDate.now().atStartOfDay());
    }

    private String generateInvoiceNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = invoiceRepository.countTodayInvoices(LocalDate.now().atStartOfDay()) + 1;
        return String.format("INV-%s-%04d", datePart, count);
    }
}
