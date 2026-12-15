package com.sms.main.inventory.controller;

import com.sms.main.inventory.entity.Book;
import com.sms.main.inventory.service.BookService;
import com.sms.main.shared.dto.PageResponse;
import com.sms.main.students.service.StudentService;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {
	
	private final BookService bookService;

	private final StudentService studentService;

	BookController(BookService bookService, StudentService studentService) {
		this.bookService = bookService;
		this.studentService = studentService;
	}

	// Create
    @PostMapping
    public Book createBook(@RequestBody Book book) {
        return bookService.saveBook(book);
    }
	
	@GetMapping
	public PageResponse<Book> getBooksForStudent(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) String level,
			HttpSession session) {

		String userKey = (String) session.getAttribute("userKey");
		String role = (String) session.getAttribute("role");

		if (userKey == null) {
			throw new RuntimeException("Unauthorized");
		}

		Pageable pageable = PageRequest.of(page, size);
		Page<Book> bookPage;

		if ("ADMIN".equals(role) || "REGISTRAR".equals(role) || "CASHIER".equals(role)) {
			// Admin, Registrar, and Cashier can see every book.
			if (level == null || level.isBlank()) {
				bookPage = bookService.getAllBooks(pageable);
			} else {
				bookPage = bookService.getBooksByLevel(level, pageable);
			}
		} else {
			// ✅ Students restricted to their own levels
			List<String> levels = studentService.getDistinctLevelsByUserKey(userKey);

			if (level == null || level.isBlank()) {
				// Return all books under student’s allowed levels
				bookPage = bookService.getBooksByLevels(levels, pageable);
			} else {
				// Search by partial match, but restricted to allowed levels
				bookPage = bookService.getBooksByLevels(List.of(level), pageable);
			}
		}

		PageResponse<Book> response = new PageResponse<>();
		response.setContent(bookPage.getContent());
		response.setPageNumber(bookPage.getNumber());
		response.setPageSize(bookPage.getSize());
		response.setTotalElements(bookPage.getTotalElements());
		response.setTotalPages(bookPage.getTotalPages());

		return response;
	}

	// Read one
    @GetMapping("/{id}")
    public Optional<Book> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    // Update
    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id, @RequestBody Book book) {
        book.setId(id);
        return bookService.saveBook(book);
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok("Book deleted successfully");
    }
	
}
