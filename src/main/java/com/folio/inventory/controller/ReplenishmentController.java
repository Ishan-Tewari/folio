package com.folio.inventory.controller;

import com.folio.inventory.model.dto.ReplenishmentOrderDTO;
import com.folio.inventory.model.enums.ReplenishmentStatus;
import com.folio.inventory.service.interfaces.ItemService;
import com.folio.inventory.service.interfaces.ReplenishmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/replenishment")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ReplenishmentController {

    private final ReplenishmentService replenishmentService;
    private final ItemService itemService;

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) ReplenishmentStatus status,
                       @RequestParam(defaultValue = "0") int page) {
        model.addAttribute("orders", replenishmentService.list(status, PageRequest.of(Math.max(0, page), 20, Sort.by("createdAt").descending())));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", ReplenishmentStatus.values());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("activePage", "replenishment");
        return "replenishment/list";
    }

    @GetMapping("/create")
    public String createForm(Model model,
                             @RequestParam(required = false) Long itemId) {
        ReplenishmentOrderDTO dto = new ReplenishmentOrderDTO();
        if (itemId != null) dto.setItemId(itemId);
        model.addAttribute("dto", dto);
        model.addAttribute("items", itemService.getActiveItems());
        model.addAttribute("activePage", "replenishment");
        return "replenishment/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("dto") ReplenishmentOrderDTO dto,
                         BindingResult result, Model model,
                         @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            model.addAttribute("items", itemService.getActiveItems());
            model.addAttribute("activePage", "replenishment");
            return "replenishment/create";
        }
        replenishmentService.createOrder(dto, user.getUsername());
        return "redirect:/replenishment";
    }

    @GetMapping("/{id}")
    public String track(@PathVariable Long id, Model model) {
        var order = replenishmentService.getById(id);
        model.addAttribute("order", order);
        model.addAttribute("statuses", ReplenishmentStatus.values());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("activePage", "replenishment");
        return "replenishment/track";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam ReplenishmentStatus newStatus) {
        replenishmentService.updateStatus(id, newStatus);
        return "redirect:/replenishment/" + id;
    }
}
