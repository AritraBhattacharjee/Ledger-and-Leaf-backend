package com.demo.Repository;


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
public interface BookRepository extends JpaRepository<Book,Long> {

	@Query("Select b from Book b WHERE b.bookName like %:bookname%")
	Page<Book> findBooksByNameContaining(@Param("bookname") String bookName, Pageable page);
	// ✅ Changed from: searchBookByBookName
	// Same functionality, just better name
	
	@Query("Select b from Book b WHERE b.bookName like %:bookname%")
	Book findBookByExactName(@Param("bookname") String bookName);
	// ✅ Changed from: searchBookByFullBookName
	// Same functionality, just better name
	
	@Query("Select COUNT(b) from Book b WHERE b.bookName like %:name%")
	int countBooksByNameContaining(@Param("name") String name);
	// ✅ Changed from: countBooksByName
	// Same functionality, just better name
	
	@Query("Select b from Book b WHERE b.author like %:author%")
	Page<Book> findBooksByAuthorContaining(@Param("author") String author, Pageable page);
	// ✅ Changed from: searchBookByAuthor
	// Same functionality, just better name
		
	@Modifying // what is this, why used
	@Transactional // what is this, why used
	@Query("Update Book b set b.totalNumberOfBooks =b.totalNumberOfBooks-1 ,b.numberOfBooksAvailable = b.numberOfBooksAvailable-1  where b.bookName=:book")
	int decreaseNumberOfBooks(@Param("book") String book);
	
	@Modifying
	@Transactional
	@Query("UPDATE Book b SET b.totalNumberOfBooks=b.totalNumberOfBooks + 1,b.numberOfBooksAvailable = b.numberOfBooksAvailable+1  where b.bookName=:bookname" )
	int UpdateNumberOfBook(@Param("bookname") String bookname);
	
	@Modifying
	@Transactional
	@Query("UPDATE Book b SET b.isActive = false, b.updatedAt = CURRENT_TIMESTAMP WHERE b.bookId = :bookId")
	int softDeleteBook(@Param("bookId") Long bookId);
	
	
}
	