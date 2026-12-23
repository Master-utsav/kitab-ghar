package org.kitabghar.book_service.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.kitabghar.book_service.dto.BookDto;
import org.kitabghar.book_service.entity.Book;
import org.kitabghar.book_service.exception.DuplicateResourceException;
import org.kitabghar.book_service.exception.ResourceNotFoundException;
import org.kitabghar.book_service.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Service
public class BookService implements IBookService {

	private static final Logger log = LoggerFactory.getLogger(BookService.class);

	private final BookRepository bookRepository;
	private final RestClient restClient;
	private final String mailServiceBaseUrl;
	private final String adminNotificationEmail;

	public BookService(
			BookRepository bookRepository,
			RestClient.Builder restClientBuilder,
			@Value("${mail.service.base-url:http://localhost:8082}") String mailServiceBaseUrl,
			@Value("${app.admin.notification-email:admin@kitabghar.org}") String adminNotificationEmail) {
		this.bookRepository = bookRepository;
		this.restClient = restClientBuilder.build();
		this.mailServiceBaseUrl = mailServiceBaseUrl;
		this.adminNotificationEmail = adminNotificationEmail;
	}

	@Override
	@Transactional
	public BookDto createBook(BookDto bookDto, String addedBy) {
		String normalizedIsbn = bookDto.getIsbn().trim();
		if (bookRepository.existsByIsbn(normalizedIsbn)) {
			throw new DuplicateResourceException("A book with ISBN already exists: " + normalizedIsbn);
		}

		Book book = new Book();
		book.setTitle(bookDto.getTitle().trim());
		book.setAuthor(bookDto.getAuthor().trim());
		book.setIsbn(normalizedIsbn);
		book.setDescription(bookDto.getDescription());
		book.setCategory(bookDto.getCategory());
		book.setPrice(bookDto.getPrice());
		book.setStockQuantity(bookDto.getStockQuantity());
		book.setCoverImageUrl(bookDto.getCoverImageUrl());
		book.setIsDeleted(false);

		Book saved = bookRepository.save(book);
		sendNewBookNotificationSafely(saved, addedBy);
		return toDto(saved);
	}

	@Override
	public BookDto getBookById(Long bookId) {
		return toDto(findActiveBookOrThrow(bookId));
	}

	@Override
	public List<BookDto> getAllBooks() {
		return bookRepository.findByIsDeletedFalse().stream()
				.map(this::toDto)
				.toList();
	}

	@Override
	public List<BookDto> getBooksByCategory(String category) {
		return bookRepository.findByCategoryIgnoreCaseAndIsDeletedFalse(category.trim()).stream()
				.map(this::toDto)
				.toList();
	}

	@Override
	public List<BookDto> searchBooks(String title) {
		return bookRepository.findByTitleContainingIgnoreCaseAndIsDeletedFalse(title.trim()).stream()
				.map(this::toDto)
				.toList();
	}

	@Override
	@Transactional
	public BookDto updateBook(Long bookId, BookDto bookDto) {
		Book book = findActiveBookOrThrow(bookId);

		String normalizedIsbn = bookDto.getIsbn().trim();
		if (!normalizedIsbn.equals(book.getIsbn()) && bookRepository.existsByIsbn(normalizedIsbn)) {
			throw new DuplicateResourceException("A book with ISBN already exists: " + normalizedIsbn);
		}

		book.setTitle(bookDto.getTitle().trim());
		book.setAuthor(bookDto.getAuthor().trim());
		book.setIsbn(normalizedIsbn);
		book.setDescription(bookDto.getDescription());
		book.setCategory(bookDto.getCategory());
		book.setPrice(bookDto.getPrice());
		book.setStockQuantity(bookDto.getStockQuantity());
		book.setCoverImageUrl(bookDto.getCoverImageUrl());

		return toDto(bookRepository.save(book));
	}

	@Override
	@Transactional
	public BookDto updateStock(Long bookId, Integer stockQuantity) {
		if (stockQuantity == null || stockQuantity < 0) {
			throw new IllegalArgumentException("Stock quantity must be zero or greater");
		}
		Book book = findActiveBookOrThrow(bookId);
		book.setStockQuantity(stockQuantity);
		return toDto(bookRepository.save(book));
	}

	@Override
	@Transactional
	public void deleteBook(Long bookId) {
		Book book = findActiveBookOrThrow(bookId);
		book.setIsDeleted(true);
		bookRepository.save(book);
	}

	private Book findActiveBookOrThrow(Long bookId) {
		return bookRepository.findByBookIdAndIsDeletedFalse(bookId)
				.orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
	}

	private void sendNewBookNotificationSafely(Book book, String addedBy) {
		try {
			String url = mailServiceBaseUrl + "/mail/admin/new-book-notification";
			Map<String, Object> payload = new LinkedHashMap<>();
			payload.put("to", adminNotificationEmail);
			payload.put("bookTitle", book.getTitle());
			payload.put("author", book.getAuthor());
			payload.put("isbn", book.getIsbn());
			payload.put("price", book.getPrice());
			if (book.getCategory() != null) {
				payload.put("category", book.getCategory());
			}
			if (addedBy != null) {
				payload.put("addedBy", addedBy);
			}

			restClient.post()
					.uri(url)
					.contentType(MediaType.APPLICATION_JSON)
					.body(payload)
					.retrieve()
					.toBodilessEntity();
		} catch (Exception ex) {
			log.warn("Failed to send new-book notification for '{}': {}", book.getTitle(), ex.getMessage());
		}
	}

	private BookDto toDto(Book book) {
		BookDto dto = new BookDto();
		dto.setBookId(book.getBookId());
		dto.setTitle(book.getTitle());
		dto.setAuthor(book.getAuthor());
		dto.setIsbn(book.getIsbn());
		dto.setDescription(book.getDescription());
		dto.setCategory(book.getCategory());
		dto.setPrice(book.getPrice());
		dto.setStockQuantity(book.getStockQuantity());
		dto.setCoverImageUrl(book.getCoverImageUrl());
		dto.setIsDeleted(book.getIsDeleted());
		dto.setCreatedAt(book.getCreatedAt());
		dto.setUpdatedAt(book.getUpdatedAt());
		return dto;
	}
}
