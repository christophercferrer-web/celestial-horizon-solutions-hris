package com.sms.main.inventory.service;

import com.sms.main.academics.entity.Grade;
import com.sms.main.inventory.entity.BookInventory;
import com.sms.main.inventory.repository.BookInventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookInventoryServiceTest {

    @Mock
    private BookInventoryRepository repository;

    @InjectMocks
    private BookInventoryService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getInventoryWithBlankSearchShouldReturnAllInventory() {
        BookInventory inventory = new BookInventory("Clean Code", "Robert", "Intermediate", "Prentice Hall", 25.5, 10);
        Page<BookInventory> page = new PageImpl<>(List.of(inventory), PageRequest.of(0, 10), 1);
        Pageable pageable = PageRequest.of(0, 10);

        when(repository.findAll(pageable)).thenReturn(page);

        Page<BookInventory> result = service.getInventory(pageable, "   ");

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Clean Code");
        verify(repository).findAll(pageable);
    }

    @Test
    void getInventoryWithSearchShouldQueryByTitleAuthorOrLevel() {
        BookInventory inventory = new BookInventory("Spring Boot", "Alex", "Advanced", "Packt", 35.0, 5);
        Page<BookInventory> page = new PageImpl<>(List.of(inventory), PageRequest.of(0, 5), 1);
        Pageable pageable = PageRequest.of(0, 5);

        when(repository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrLevelContainingIgnoreCase("spring", "spring", "spring", pageable))
                .thenReturn(page);

        Page<BookInventory> result = service.getInventory(pageable, "spring");

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getLevel()).isEqualTo("Advanced");
        verify(repository).findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrLevelContainingIgnoreCase("spring", "spring", "spring", pageable);
    }

    @Test
    void saveShouldPersistInventory() {
        BookInventory inventory = new BookInventory("JUnit Guide", "Maria", "Beginner", "Manning", 18.0, 7);
        when(repository.save(inventory)).thenReturn(inventory);

        BookInventory result = service.save(inventory);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("JUnit Guide");
        verify(repository).save(inventory);
    }

    @Test
    void updateShouldApplyChangesToExistingInventory() {
        BookInventory existing = new BookInventory("Old Title", "Old Author", "Grade 1", "Old Publisher", 10.0, 2);
        existing.setId(4L);
        BookInventory changes = new BookInventory("New Title", "New Author", "Grade 2", "New Publisher", 15.0, 8);
        when(repository.findById(4L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Optional<BookInventory> result = service.update(4L, changes);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(4L);
        assertThat(result.get().getTitle()).isEqualTo("New Title");
        assertThat(result.get().getQuantity()).isEqualTo(8);
        verify(repository).save(existing);
    }

    @Test
    void deleteShouldRemoveExistingInventory() {
        when(repository.existsById(4L)).thenReturn(true);

        assertThat(service.delete(4L)).isTrue();

        verify(repository).deleteById(4L);
    }
}
