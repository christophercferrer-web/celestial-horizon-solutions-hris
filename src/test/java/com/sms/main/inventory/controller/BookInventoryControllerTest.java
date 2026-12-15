package com.sms.main.inventory.controller;

import com.sms.main.academics.entity.Grade;
import com.sms.main.inventory.entity.BookInventory;
import com.sms.main.inventory.service.BookInventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookInventoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookInventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookInventoryService bookInventoryService;

    @Test
    void testGetBookInventoryPage() throws Exception {
        BookInventory inventory = new BookInventory("Math Basics", "Alice", "Grade 1", "O'Reilly", 29.99, 15);

        Page<BookInventory> page = new PageImpl<>(List.of(inventory), PageRequest.of(0, 10), 1);
        when(bookInventoryService.getInventory(any(Pageable.class), any())).thenReturn(page);

        mockMvc.perform(get("/api/book-inventory?page=0&size=10").accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Math Basics"))
                .andExpect(jsonPath("$.content[0].quantity").value(15))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void testCreateBookInventory() throws Exception {
        BookInventory inventory = new BookInventory("Science Basics", "Bob", "Grade 2", "Pearson", 39.99, 20);
        inventory.setId(1L);
        when(bookInventoryService.save(any(BookInventory.class))).thenReturn(inventory);

        mockMvc.perform(post("/api/book-inventory")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Science Basics\",\"author\":\"Bob\",\"level\":\"Grade 2\",\"publishing\":\"Pearson\",\"price\":39.99,\"quantity\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Science Basics"))
                .andExpect(jsonPath("$.quantity").value(20));

        verify(bookInventoryService).save(any(BookInventory.class));
    }

    @Test
    void testGetBookInventoryById() throws Exception {
        BookInventory inventory = new BookInventory("Math Basics", "Alice", "Grade 1", "Pearson", 29.99, 15);
        inventory.setId(3L);
        when(bookInventoryService.getById(3L)).thenReturn(Optional.of(inventory));

        mockMvc.perform(get("/api/book-inventory/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.title").value("Math Basics"));
    }

    @Test
    void testUpdateBookInventory() throws Exception {
        BookInventory inventory = new BookInventory("Updated Title", "Alice", "Grade 1", "Pearson", 35.00, 12);
        inventory.setId(3L);
        when(bookInventoryService.update(eq(3L), any(BookInventory.class))).thenReturn(Optional.of(inventory));

        mockMvc.perform(put("/api/book-inventory/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated Title\",\"author\":\"Alice\",\"level\":\"Grade 1\",\"publishing\":\"Pearson\",\"price\":35.0,\"quantity\":12}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.quantity").value(12));
    }

    @Test
    void testDeleteBookInventory() throws Exception {
        when(bookInventoryService.delete(3L)).thenReturn(true);

        mockMvc.perform(delete("/api/book-inventory/3"))
                .andExpect(status().isNoContent());

        verify(bookInventoryService).delete(3L);
    }

}