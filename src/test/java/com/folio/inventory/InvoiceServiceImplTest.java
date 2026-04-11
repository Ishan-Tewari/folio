package com.folio.inventory;

import com.folio.inventory.exception.InsufficientStockException;
import com.folio.inventory.model.dto.InvoiceDTO;
import com.folio.inventory.model.dto.InvoiceLineItemDTO;
import com.folio.inventory.model.entity.Book;
import com.folio.inventory.model.entity.Gift;
import com.folio.inventory.model.entity.Invoice;
import com.folio.inventory.model.entity.User;
import com.folio.inventory.model.enums.PaymentMethod;
import com.folio.inventory.repository.InvoiceRepository;
import com.folio.inventory.repository.UserRepository;
import com.folio.inventory.service.impl.InvoiceServiceImpl;
import com.folio.inventory.service.interfaces.ItemService;
import com.folio.inventory.service.strategy.StandardPricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock InvoiceRepository invoiceRepository;
    @Mock UserRepository userRepository;
    @Mock ItemService itemService;

    InvoiceServiceImpl invoiceService;

    private Book book;
    private Gift gift;

    @BeforeEach
    void setUp() {
        invoiceService = new InvoiceServiceImpl(invoiceRepository, userRepository, itemService, new StandardPricingStrategy());

        book = new Book();
        book.setName("Test Book");
        book.setPrice(new BigDecimal("200.00"));
        book.setQuantity(10);
        book.setLowStockThreshold(5);

        gift = new Gift();
        gift.setName("Gift Item");
        gift.setPrice(new BigDecimal("100.00"));
        gift.setQuantity(5);
        gift.setLowStockThreshold(2);
    }

    @Test
    void createInvoice_shouldApplyZeroTaxForBooks() {
        InvoiceLineItemDTO line = new InvoiceLineItemDTO();
        line.setItemId(1L);
        line.setQuantity(2);

        InvoiceDTO dto = new InvoiceDTO();
        dto.setPaymentMethod(PaymentMethod.CASH);
        dto.setLineItems(List.of(line));

        User admin = new User();
        admin.setUsername("admin");

        when(itemService.getById(1L)).thenReturn(book);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(invoiceRepository.countTodayInvoices(any())).thenReturn(0L);
        when(invoiceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Invoice invoice = invoiceService.createInvoice(dto, "admin");

        assertThat(invoice.getTaxAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(invoice.getSubtotal()).isEqualByComparingTo(new BigDecimal("400.00"));
        assertThat(invoice.getTotalAmount()).isEqualByComparingTo(new BigDecimal("400.00"));
        verify(itemService).adjustStock(1L, -2);
    }

    @Test
    void createInvoice_shouldApply18PercentTaxForNonBooks() {
        InvoiceLineItemDTO line = new InvoiceLineItemDTO();
        line.setItemId(2L);
        line.setQuantity(1);

        InvoiceDTO dto = new InvoiceDTO();
        dto.setPaymentMethod(PaymentMethod.UPI);
        dto.setLineItems(List.of(line));

        User staff = new User();
        staff.setUsername("staff");

        when(itemService.getById(2L)).thenReturn(gift);
        when(userRepository.findByUsername("staff")).thenReturn(Optional.of(staff));
        when(invoiceRepository.countTodayInvoices(any())).thenReturn(0L);
        when(invoiceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Invoice invoice = invoiceService.createInvoice(dto, "staff");

        // subtotal = 100, tax = 18
        assertThat(invoice.getTaxAmount()).isEqualByComparingTo(new BigDecimal("18.00"));
        assertThat(invoice.getTotalAmount()).isEqualByComparingTo(new BigDecimal("118.00"));
    }

    @Test
    void createInvoice_whenInsufficientStock_shouldThrow() {
        InvoiceLineItemDTO line = new InvoiceLineItemDTO();
        line.setItemId(1L);
        line.setQuantity(100); // more than available (10)

        InvoiceDTO dto = new InvoiceDTO();
        dto.setPaymentMethod(PaymentMethod.CASH);
        dto.setLineItems(List.of(line));

        User admin = new User();
        admin.setUsername("admin");

        when(itemService.getById(1L)).thenReturn(book);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> invoiceService.createInvoice(dto, "admin"))
                .isInstanceOf(InsufficientStockException.class);
        verify(itemService, never()).adjustStock(any(), anyInt());
    }
}
