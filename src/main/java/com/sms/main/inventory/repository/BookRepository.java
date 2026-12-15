package com.sms.main.inventory.repository;

import com.sms.main.inventory.entity.Book;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
	
    Page<Book> findByLevel(String level, Pageable pageable);

    // ✅ Exact match (case-insensitive)
    Page<Book> findByLevelIgnoreCase(String level, Pageable pageable);

    // ✅ Multiple levels at once
    Page<Book> findByLevelIn(List<String> levels, Pageable pageable);

    Page<Book> findByLevelContainingIgnoreCase(String level, Pageable pageable);

    Page<Book> findByLevelInIgnoreCase(List<String> levels, Pageable pageable);
    
}   