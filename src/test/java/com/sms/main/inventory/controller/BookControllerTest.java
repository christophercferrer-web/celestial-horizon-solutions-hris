package com.sms.main.inventory.controller;

import com.sms.main.inventory.entity.Book;
import com.sms.main.inventory.service.BookService;
import com.sms.main.students.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @MockBean
    private StudentService studentService;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
    }

    @Test
    void testGetBooksForAdmin() throws Exception {
        session.setAttribute("userKey", "user123");
        session.setAttribute("role", "ADMIN");

        Book b1 = new Book("Java Basics", "Alice", "Beginner", "O'Reilly", 29.99);
        Page<Book> page = new PageImpl<>(List.of(b1), PageRequest.of(0, 10), 1);

        when(bookService.getAllBooks(any())).thenReturn(page);

        mockMvc.perform(get("/api/books").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Java Basics"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

}