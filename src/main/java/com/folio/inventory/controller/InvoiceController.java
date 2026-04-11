package com.folio.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.folio.inventory.model.dto.InvoiceDTO;
import com.folio.inventory.model.enums.PaymentMethod;
import com.folio.inventory.service.interfaces.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/invoices")
@RequiredArgsConstructor
@Slf4j
public class InvoiceController {

    private final InvoiceService invoiceService;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(defaultValue = "0") int page) {
        model.addAttribute("invoices", invoiceService.list(from, to, PageRequest.of(Math.max(0, page), 20)));
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("activePage", "invoices");
        return "invoices/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("activePage", "invoices");
        return "invoices/create";
    }

    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<?> create(@Valid @RequestBody InvoiceDTO dto,
                                    @AuthenticationPrincipal UserDetails user) {
        try {
            var invoice = invoiceService.createInvoice(dto, user.getUsername());
            return ResponseEntity.ok(java.util.Map.of("id", invoice.getId(), "invoiceNumber", invoice.getInvoiceNumber()));
        } catch (com.folio.inventory.exception.InsufficientStockException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Invoice creation failed for user {}: {}", user.getUsername(), e.getMessage(), e);
            return ResponseEntity.internalServerError().body(java.util.Map.of("error", "Invoice creation failed. Please try again."));
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("invoice", invoiceService.getById(id));
        model.addAttribute("activePage", "invoices");
        return "invoices/view";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        byte[] pdfBytes = invoiceService.generatePdf(id);
        String filename = "invoice-" + id + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
