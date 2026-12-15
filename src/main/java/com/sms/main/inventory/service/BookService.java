package com.sms.main.inventory.service;

import com.sms.main.inventory.entity.Book;
import com.sms.main.inventory.repository.BookRepository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@SuppressWarnings("null")
public class BookService {
	
    private final BookRepository bookRepository;

    public BookService(BookRepository repository) {
        this.bookRepository = repository;
    }

    public Book saveBook(Book book) {
        return bookRepository.save(book);
    }

    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public Page<Book> getBooksByLevels(List<String> levels, Pageable pageable) {
        return bookRepository.findByLevelIn(levels, pageable);
    }

    public Page<Book> getBooksByLevel(String level, Pageable pageable) {
        // 🔑 If blank, return all
        if (level == null || level.isBlank()) {
            return bookRepository.findAll(pageable);
        }
        // Otherwise, search by partial match
        return bookRepository.findByLevelContainingIgnoreCase(level, pageable);
    }

    public Page<Book> getBooksByGrade(String level, Pageable pageable) {
        return bookRepository.findByLevel(level, pageable);
    }

    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Transactional
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }
    
}