package com.folio.inventory.controller;

import com.folio.inventory.model.dto.ItemDTO;
import com.folio.inventory.model.entity.Item;
import com.folio.inventory.model.enums.ItemType;
import com.folio.inventory.repository.CategoryRepository;
import com.folio.inventory.repository.ShelfRepository;
import com.folio.inventory.service.interfaces.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;
    private final CategoryRepository categoryRepository;
    private final ShelfRepository shelfRepository;

    @GetMapping
    public String list(Model model,
                       @RequestParam(defaultValue = "") String query,
                       @RequestParam(required = false) ItemType type,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "0") int page) {
        Page<Item> items = itemService.search(query, type, categoryId,
                PageRequest.of(Math.max(0, page), 20, Sort.by("name")));
        model.addAttribute("items", items);
        model.addAttribute("query", query);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("itemTypes", ItemType.values());
        model.addAttribute("activePage", "items");
        return "items/list";
    }

    @GetMapping("/search")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> search(@RequestParam String query) {
        Page<Item> results = itemService.search(query, null, null, PageRequest.of(0, 10));
        List<Map<String, Object>> data = results.getContent().stream().map(item -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", item.getId());
            m.put("name", item.getName());
            m.put("type", item.getItemType().name());
            m.put("price", item.getPrice());
            m.put("quantity", item.getQuantity());
            m.put("shelf", item.getShelf() != null ? item.getShelf().getCode() : "—");
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(data);
    }

    @GetMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addForm(Model model) {
        model.addAttribute("itemDTO", new ItemDTO());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("shelves", shelfRepository.findAll());
        model.addAttribute("itemTypes", ItemType.values());
        model.addAttribute("activePage", "items");
        return "items/add";
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String add(@Valid @ModelAttribute ItemDTO itemDTO, BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            model.addAttribute("shelves", shelfRepository.findAll());
            model.addAttribute("itemTypes", ItemType.values());
            model.addAttribute("activePage", "items");
            return "items/add";
        }
        itemService.addItem(itemDTO);
        return "redirect:/items";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model) {
        Item item = itemService.getById(id);
        ItemDTO dto = toDTO(item);
        model.addAttribute("itemDTO", dto);
        model.addAttribute("item", item);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("shelves", shelfRepository.findAll());
        model.addAttribute("itemTypes", ItemType.values());
        model.addAttribute("activePage", "items");
        return "items/edit";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute ItemDTO itemDTO,
                       BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("item", itemService.getById(id));
            model.addAttribute("categories", categoryRepository.findAll());
            model.addAttribute("shelves", shelfRepository.findAll());
            model.addAttribute("itemTypes", ItemType.values());
            model.addAttribute("activePage", "items");
            return "items/edit";
        }
        itemService.updateItem(id, itemDTO);
        return "redirect:/items";
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public String deactivate(@PathVariable Long id) {
        itemService.deactivateItem(id);
        return "redirect:/items";
    }

    private ItemDTO toDTO(Item item) {
        ItemDTO dto = new ItemDTO();
        dto.setName(item.getName());
        dto.setItemType(item.getItemType());
        dto.setPrice(item.getPrice());
        dto.setQuantity(item.getQuantity());
        dto.setLowStockThreshold(item.getLowStockThreshold());
        if (item.getCategory() != null) dto.setCategoryId(item.getCategory().getId());
        if (item.getShelf() != null) dto.setShelfId(item.getShelf().getId());
        if (item instanceof com.folio.inventory.model.entity.Book b) {
            dto.setAuthor(b.getAuthor());
            dto.setIsbn(b.getIsbn());
            dto.setPublisher(b.getPublisher());
            dto.setPublicationYear(b.getPublicationYear());
        } else if (item instanceof com.folio.inventory.model.entity.Stationery s) {
            dto.setBrand(s.getBrand());
        } else if (item instanceof com.folio.inventory.model.entity.Gift g) {
            dto.setOccasion(g.getOccasion());
        }
        return dto;
    }
}
