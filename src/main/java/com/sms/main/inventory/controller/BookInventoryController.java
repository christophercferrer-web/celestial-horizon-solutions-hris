package com.sms.main.inventory.controller;

import com.sms.main.inventory.entity.BookInventory;
import com.sms.main.inventory.service.BookInventoryService;
import com.sms.main.shared.dto.PageResponse;
import com.sms.main.shared.util.PageResponseUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/book-inventory")
public class BookInventoryController {

    private final BookInventoryService bookInventoryService;

    public BookInventoryController(BookInventoryService bookInventoryService) {
        this.bookInventoryService = bookInventoryService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<BookInventory>> getInventory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {

        Pageable pageable = PageRequest.of(page, size);
        Page<BookInventory> inventoryPage = bookInventoryService.getInventory(pageable, search);
        return ResponseEntity.ok(PageResponseUtil.fromPage(inventoryPage));
    }

    @PostMapping
    public ResponseEntity<BookInventory> createInventory(@RequestBody BookInventory inventory) {
        return ResponseEntity.ok(bookInventoryService.save(inventory));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookInventory> getInventoryById(@PathVariable Long id) {
        return bookInventoryService.getById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookInventory> updateInventory(
            @PathVariable Long id,
            @RequestBody BookInventory inventory) {
        return bookInventoryService.update(id, inventory)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventory(@PathVariable Long id) {
        return bookInventoryService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

}