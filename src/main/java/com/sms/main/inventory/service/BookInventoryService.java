package com.sms.main.inventory.service;

import com.sms.main.inventory.entity.BookInventory;
import com.sms.main.inventory.repository.BookInventoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BookInventoryService {

    private final BookInventoryRepository repository;

    public BookInventoryService(BookInventoryRepository repository) {
        this.repository = repository;
    }

    public Page<BookInventory> getInventory(Pageable pageable, String search) {
        if (search == null || search.isBlank()) {
            return repository.findAll(pageable);
        }
        return repository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrLevelContainingIgnoreCase(
                search, search, search, pageable);
    }

    public BookInventory save(BookInventory inventory) {
        return repository.save(inventory);
    }

    public Optional<BookInventory> getById(Long id) {
        return repository.findById(id);
    }

    public Optional<BookInventory> update(Long id, BookInventory changes) {
        return repository.findById(id).map(inventory -> {
            inventory.setTitle(changes.getTitle());
            inventory.setAuthor(changes.getAuthor());
            inventory.setLevel(changes.getLevel());
            inventory.setPublishing(changes.getPublishing());
            inventory.setPrice(changes.getPrice());
            inventory.setQuantity(changes.getQuantity());
            return repository.save(inventory);
        });
    }

    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }

}