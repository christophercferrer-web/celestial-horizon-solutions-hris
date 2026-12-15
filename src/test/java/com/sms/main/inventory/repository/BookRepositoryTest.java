package com.sms.main.inventory.repository;

import com.sms.main.inventory.entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@SuppressWarnings("null")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    void testFindByLevel() {
        // Arrange
        Book b1 = new Book("Java Basics", "Alice", "Beginner", "O'Reilly", 29.99);
        Book b2 = new Book("Spring Boot Advanced", "Bob", "Advanced", "Packt", 49.99);
        bookRepository.saveAll(Arrays.asList(b1, b2));

        // Act
        Page<Book> beginnerBooks = bookRepository.findByLevel("Beginner", PageRequest.of(0, 10));

        // Assert
        assertThat(beginnerBooks).hasSize(1);
        assertThat(beginnerBooks.getContent().get(0).getTitle()).isEqualTo("Java Basics");
    }

    @Test
    void testFindByLevelIn() {
        // Arrange
        Book b1 = new Book("Java Basics", "Alice", "Beginner", "O'Reilly", 29.99);
        Book b2 = new Book("Spring Boot Advanced", "Bob", "Advanced", "Packt", 49.99);
        Book b3 = new Book("Hibernate Guide", "Carol", "Intermediate", "Manning", 39.99);
        bookRepository.saveAll(Arrays.asList(b1, b2, b3));

        // Act
        Page<Book> selectedBooks = bookRepository.findByLevelIn(
                Arrays.asList("Beginner", "Intermediate"),
                PageRequest.of(0, 10)
        );

        // Assert
        assertThat(selectedBooks).hasSize(2);
        assertThat(selectedBooks.getContent())
                .extracting(Book::getLevel)
                .containsExactlyInAnyOrder("Beginner", "Intermediate");
    }
    
}