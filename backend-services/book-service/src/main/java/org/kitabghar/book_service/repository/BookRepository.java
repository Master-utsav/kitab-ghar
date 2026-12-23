package org.kitabghar.book_service.repository;

import java.util.List;
import java.util.Optional;

import org.kitabghar.book_service.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
	List<Book> findByIsDeletedFalse();
	Optional<Book> findByBookIdAndIsDeletedFalse(Long bookId);
	Optional<Book> findByIsbn(String isbn);
	boolean existsByIsbn(String isbn);
	List<Book> findByCategoryIgnoreCaseAndIsDeletedFalse(String category);
	List<Book> findByTitleContainingIgnoreCaseAndIsDeletedFalse(String title);
}
