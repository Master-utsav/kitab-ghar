package org.kitabghar.book_service.service;

import java.util.List;

import org.kitabghar.book_service.dto.BookDto;

public interface IBookService {
	BookDto createBook(BookDto bookDto, String addedBy);
	BookDto getBookById(Long bookId);
	List<BookDto> getAllBooks();
	List<BookDto> getBooksByCategory(String category);
	List<BookDto> searchBooks(String title);
	BookDto updateBook(Long bookId, BookDto bookDto);
	BookDto updateStock(Long bookId, Integer stockQuantity);
	void deleteBook(Long bookId);
}
