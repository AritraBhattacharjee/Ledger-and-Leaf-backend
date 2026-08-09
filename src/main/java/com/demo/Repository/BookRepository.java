package com.demo.Repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.demo.Model.Book;

import jakarta.transaction.Transactional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("SELECT b FROM Book b WHERE LOWER(b.bookName) LIKE LOWER(CONCAT('%', :bookname, '%'))")
    Page<Book> findBooksByNameContaining(@Param("bookname") String bookName, Pageable page);

    Optional<Book> findByBookNameIgnoreCase(String bookName);

    @Query("SELECT COUNT(b) FROM Book b WHERE LOWER(b.bookName) LIKE LOWER(CONCAT('%', :name, '%'))")
    int countBooksByNameContaining(@Param("name") String name);

    @Query("SELECT b FROM Book b WHERE LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))")
    Page<Book> findBooksByAuthorContaining(@Param("author") String author, Pageable page);

    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.totalNumberOfBooks = b.totalNumberOfBooks - 1, b.numberOfBooksAvailable = b.numberOfBooksAvailable - 1 WHERE b.bookName = :book")
    int decreaseNumberOfBooks(@Param("book") String book);

    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.totalNumberOfBooks = b.totalNumberOfBooks + 1, b.numberOfBooksAvailable = b.numberOfBooksAvailable + 1 WHERE b.bookName = :bookname")
    int UpdateNumberOfBook(@Param("bookname") String bookname);

    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.isActive = false, b.updatedAt = CURRENT_TIMESTAMP WHERE b.bookId = :bookId")
    int softDeleteBook(@Param("bookId") Long bookId);
}
