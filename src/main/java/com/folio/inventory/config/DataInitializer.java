package com.folio.inventory.config;

import com.folio.inventory.model.dto.ItemDTO;
import com.folio.inventory.model.entity.Category;
import com.folio.inventory.model.entity.Shelf;
import com.folio.inventory.model.entity.User;
import com.folio.inventory.model.enums.ItemType;
import com.folio.inventory.model.enums.Role;
import com.folio.inventory.repository.CategoryRepository;
import com.folio.inventory.repository.ItemRepository;
import com.folio.inventory.repository.ShelfRepository;
import com.folio.inventory.repository.UserRepository;
import com.folio.inventory.service.interfaces.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ShelfRepository shelfRepository;
    private final ItemRepository itemRepository;
    private final ItemService itemService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        List<Category> categories = seedCategories();
        List<Shelf> shelves = seedShelves();
        seedItems(categories, shelves);
    }

    private void seedUsers() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("Administrator");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
        if (!userRepository.existsByUsername("staff")) {
            User staff = new User();
            staff.setUsername("staff");
            staff.setPassword(passwordEncoder.encode("staff123"));
            staff.setFullName("Staff Member");
            staff.setRole(Role.STAFF);
            userRepository.save(staff);
        }
    }

    private List<Category> seedCategories() {
        String[] names = {"Fiction", "Non-Fiction", "Stationery Supplies", "Art & Craft", "Gifts & Novelties"};
        for (String name : names) {
            if (!categoryRepository.existsByName(name)) {
                Category c = new Category();
                c.setName(name);
                categoryRepository.save(c);
            }
        }
        return categoryRepository.findAll();
    }

    private List<Shelf> seedShelves() {
        Object[][] data = {
            {"A1", "Ground floor – left", 100},
            {"A2", "Ground floor – right", 100},
            {"B1", "First floor – fiction", 80},
            {"B2", "First floor – stationery", 80}
        };
        for (Object[] row : data) {
            if (!shelfRepository.existsByCode((String) row[0])) {
                Shelf s = new Shelf();
                s.setCode((String) row[0]);
                s.setLocationDescription((String) row[1]);
                s.setCapacity((int) row[2]);
                shelfRepository.save(s);
            }
        }
        return shelfRepository.findAll();
    }

    private void seedItems(List<Category> categories, List<Shelf> shelves) {
        if (itemRepository.count() > 0) return;

        Category fiction = categories.stream().filter(c -> c.getName().equals("Fiction")).findFirst().orElse(null);
        Category nonFiction = categories.stream().filter(c -> c.getName().equals("Non-Fiction")).findFirst().orElse(null);
        Category stationeryCat = categories.stream().filter(c -> c.getName().equals("Stationery Supplies")).findFirst().orElse(null);
        Category giftCat = categories.stream().filter(c -> c.getName().equals("Gifts & Novelties")).findFirst().orElse(null);
        Shelf shelfB1 = shelves.stream().filter(s -> s.getCode().equals("B1")).findFirst().orElse(null);
        Shelf shelfB2 = shelves.stream().filter(s -> s.getCode().equals("B2")).findFirst().orElse(null);
        Shelf shelfA1 = shelves.stream().filter(s -> s.getCode().equals("A1")).findFirst().orElse(null);

        // Books
        createBook("The Alchemist", "Paulo Coelho", "9780062315007", "HarperCollins", 1988, new BigDecimal("350.00"), 25, fiction, shelfB1);
        createBook("Atomic Habits", "James Clear", "9780735211292", "Avery", 2018, new BigDecimal("499.00"), 5, nonFiction, shelfB1);
        createBook("Rich Dad Poor Dad", "Robert Kiyosaki", "9781612680194", "Plata Publishing", 1997, new BigDecimal("299.00"), 12, nonFiction, shelfB1);
        createBook("Harry Potter and the Philosopher's Stone", "J.K. Rowling", "9780747532699", "Bloomsbury", 1997, new BigDecimal("450.00"), 3, fiction, shelfB1);
        createBook("Deep Work", "Cal Newport", "9781455586691", "Grand Central", 2016, new BigDecimal("399.00"), 8, nonFiction, shelfB1);

        // Stationery
        createStationery("Classmate Notebook A4", "Classmate", new BigDecimal("60.00"), 50, stationeryCat, shelfB2);
        createStationery("Parker Ballpoint Pen", "Parker", new BigDecimal("120.00"), 2, stationeryCat, shelfB2);
        createStationery("Staedtler Pencils Set", "Staedtler", new BigDecimal("180.00"), 20, stationeryCat, shelfB2);

        // Gifts
        createGift("Bookmark Set – Floral", "Birthday", new BigDecimal("150.00"), 15, giftCat, shelfA1);
        createGift("Reading Light Clip-On", "General", new BigDecimal("250.00"), 7, giftCat, shelfA1);
    }

    private void createBook(String name, String author, String isbn, String publisher,
                             int year, BigDecimal price, int qty, Category cat, Shelf shelf) {
        ItemDTO dto = new ItemDTO();
        dto.setItemType(ItemType.BOOK);
        dto.setName(name);
        dto.setPrice(price);
        dto.setQuantity(qty);
        dto.setLowStockThreshold(10);
        dto.setAuthor(author);
        dto.setIsbn(isbn);
        dto.setPublisher(publisher);
        dto.setPublicationYear(year);
        if (cat != null) dto.setCategoryId(cat.getId());
        if (shelf != null) dto.setShelfId(shelf.getId());
        itemService.addItem(dto);
    }

    private void createStationery(String name, String brand, BigDecimal price, int qty, Category cat, Shelf shelf) {
        ItemDTO dto = new ItemDTO();
        dto.setItemType(ItemType.STATIONERY);
        dto.setName(name);
        dto.setPrice(price);
        dto.setQuantity(qty);
        dto.setLowStockThreshold(10);
        dto.setBrand(brand);
        if (cat != null) dto.setCategoryId(cat.getId());
        if (shelf != null) dto.setShelfId(shelf.getId());
        itemService.addItem(dto);
    }

    private void createGift(String name, String occasion, BigDecimal price, int qty, Category cat, Shelf shelf) {
        ItemDTO dto = new ItemDTO();
        dto.setItemType(ItemType.GIFT);
        dto.setName(name);
        dto.setPrice(price);
        dto.setQuantity(qty);
        dto.setLowStockThreshold(10);
        dto.setOccasion(occasion);
        if (cat != null) dto.setCategoryId(cat.getId());
        if (shelf != null) dto.setShelfId(shelf.getId());
        itemService.addItem(dto);
    }
}
