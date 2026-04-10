package com.folio.inventory.controller;

import com.folio.inventory.service.interfaces.ShelfService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/shelves")
@RequiredArgsConstructor
public class ShelfController {

    private final ShelfService shelfService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("shelves", shelfService.listAll());
        model.addAttribute("activePage", "shelves");
        return "shelves/list";
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String manage(@PathVariable Long id, Model model) {
        model.addAttribute("shelf", shelfService.getById(id));
        model.addAttribute("items", shelfService.getItemsOnShelf(id));
        model.addAttribute("activePage", "shelves");
        return "shelves/manage";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String create(@RequestParam String code,
                         @RequestParam(defaultValue = "") String locationDescription,
                         @RequestParam(defaultValue = "100") int capacity) {
        shelfService.create(code, locationDescription, capacity);
        return "redirect:/shelves";
    }

    @PostMapping("/{id}/update")
    @PreAuthorize("hasRole('ADMIN')")
    public String update(@PathVariable Long id,
                         @RequestParam String code,
                         @RequestParam(defaultValue = "") String locationDescription,
                         @RequestParam(defaultValue = "100") int capacity) {
        shelfService.update(id, code, locationDescription, capacity);
        return "redirect:/shelves";
    }
}
