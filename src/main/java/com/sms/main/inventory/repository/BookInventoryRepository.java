package com.sms.main.inventory.repository;

import com.sms.main.inventory.entity.BookInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookInventoryRepository extends JpaRepository<BookInventory, Long> {

    Page<BookInventory> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrLevelContainingIgnoreCase(
            String title,
            String author,
            String level,
            Pageable pageable);
}