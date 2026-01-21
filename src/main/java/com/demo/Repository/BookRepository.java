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

	@Query("Select b from Book b WHERE b.BOOK_NAME like %:bookname%")
	Book searchBookByBookName(@Param("bookname") String bookName);
	
	@Query("Select COUNT(b) from Book b WHERE b.BOOK_NAME like %:name%")
	int countBooksByName(@Param("name") String name);
	
	@Query("Select b from Book b WHERE b.AUTHOR like %:author%")
	Page<Book> searchBookByAuthor(@Param("author") String author, Pageable Page);
		
	@Modifying // what is this, why used
	@Transactional // what is this, why used
	@Query("Update Book b set b.TotalNumberOfBooks =b.TotalNumberOfBooks-1 ,b.NumberOfBooksAvailable = b.NumberOfBooksAvailable-1  where b.BOOK_NAME=:book")
	int decreaseNumberOfBooks(@Param("book") String book);
	
	@Modifying
	@Transactional
	@Query("UPDATE Book b SET b.TotalNumberOfBooks=b.TotalNumberOfBooks + 1,b.NumberOfBooksAvailable = b.NumberOfBooksAvailable+1  where b.BOOK_NAME=:bookname" )
	int UpdateNumberOfBook(@Param("bookname") String bookname);
	
	
}
	