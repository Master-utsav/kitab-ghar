package org.kitabghar.book_service.controllers;

import java.util.List;

import org.kitabghar.book_service.dto.ApiResponse;
import org.kitabghar.book_service.dto.BookDto;
import org.kitabghar.book_service.enums.ResponseStatus;
import org.kitabghar.book_service.service.IBookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

	private final IBookService bookService;

	public BookController(IBookService bookService) {
		this.bookService = bookService;
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<BookDto>>> getAllBooks() {
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Books fetched successfully",
				bookService.getAllBooks()
		));
	}

	@GetMapping("/{bookId}")
	public ResponseEntity<ApiResponse<BookDto>> getBookById(@PathVariable Long bookId) {
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Book fetched successfully",
				bookService.getBookById(bookId)
		));
	}

	@GetMapping("/category/{category}")
	public ResponseEntity<ApiResponse<List<BookDto>>> getBooksByCategory(@PathVariable String category) {
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Books fetched successfully",
				bookService.getBooksByCategory(category)
		));
	}

	@GetMapping("/search")
	public ResponseEntity<ApiResponse<List<BookDto>>> searchBooks(@RequestParam("title") String title) {
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Books fetched successfully",
				bookService.searchBooks(title)
		));
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<BookDto>> createBook(
			@Valid @RequestBody BookDto bookDto,
			Authentication authentication) {
		String addedBy = authentication != null ? authentication.getName() : "admin";
		BookDto created = bookService.createBook(bookDto, addedBy);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(
						HttpStatus.CREATED,
						ResponseStatus.SUCCESS,
						"Book created successfully",
						created
				));
	}

	@PutMapping("/{bookId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<BookDto>> updateBook(
			@PathVariable Long bookId,
			@Valid @RequestBody BookDto bookDto) {
		BookDto updated = bookService.updateBook(bookId, bookDto);
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Book updated successfully",
				updated
		));
	}

	@PatchMapping("/{bookId}/stock")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<BookDto>> updateStock(
			@PathVariable Long bookId,
			@RequestParam("quantity") Integer quantity) {
		BookDto updated = bookService.updateStock(bookId, quantity);
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Book stock updated successfully",
				updated
		));
	}

	@DeleteMapping("/{bookId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable Long bookId) {
		bookService.deleteBook(bookId);
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Book deleted successfully",
				null
		));
	}
}
