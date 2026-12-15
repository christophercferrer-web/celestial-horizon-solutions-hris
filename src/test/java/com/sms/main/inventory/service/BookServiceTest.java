package com.sms.main.inventory.service;

import com.sms.main.inventory.entity.Book;
import com.sms.main.inventory.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllBooks() {
        Book b1 = new Book("Java Basics", "Alice", "Beginner", "O'Reilly", 29.99);
        Book b2 = new Book("Spring Boot Advanced", "Bob", "Advanced", "Packt", 49.99);
        Page<Book> page = new PageImpl<>(Arrays.asList(b1, b2));

        when(bookRepository.findAll(PageRequest.of(0, 10))).thenReturn(page);

        Page<Book> result = bookService.getAllBooks(PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        verify(bookRepository).findAll(PageRequest.of(0, 10));
    }

    @Test
    void testGetBooksByLevels() {
        Book b1 = new Book("Hibernate Guide", "Carol", "Intermediate", "Manning", 39.99);
        List<String> levels = Arrays.asList("Intermediate", "Advanced");
        Page<Book> page = new PageImpl<>(List.of(b1));

        when(bookRepository.findByLevelIn(levels, PageRequest.of(0, 5))).thenReturn(page);

        Page<Book> result = bookService.getBooksByLevels(levels, PageRequest.of(0, 5));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getLevel()).isEqualTo("Intermediate");
        verify(bookRepository).findByLevelIn(levels, PageRequest.of(0, 5));
    }

    @Test
    void testGetBooksByGrade() {
        Book b1 = new Book("Python Basics", "Dave", "Beginner", "O'Reilly", 19.99);
        Page<Book> page = new PageImpl<>(List.of(b1));

        when(bookRepository.findByLevel("Beginner", PageRequest.of(0, 3))).thenReturn(page);

        Page<Book> result = bookService.getBooksByGrade("Beginner", PageRequest.of(0, 3));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Python Basics");
        verify(bookRepository).findByLevel("Beginner", PageRequest.of(0, 3));
    }
    
}