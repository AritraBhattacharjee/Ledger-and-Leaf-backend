package com.demo.Controller;

import com.demo.DTO.BookDeleteDTO;
import com.demo.DTO.BookResponse;
import com.demo.Messages.GlobalMessages;
import com.demo.Model.Book;
import com.demo.Service.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
public class BookController {

	private BookService bookservice;
	
	public BookController(BookService bookservice) {
		this.bookservice = bookservice;
	}
	
	@PostMapping("/addbooks")
	public ResponseEntity<?> addBooks(
			@Valid @RequestBody List<Book> books
			)
	{
	
		List<Book> createdBooks = bookservice.createBook(books);
        return ResponseEntity.status(201).body(
            new GlobalMessages(201, "Books processed successfully", createdBooks)
        );
		
	}
	@GetMapping("/listAllBooks")
	public ResponseEntity<?> ListAllBooks(
			@RequestParam(defaultValue = "asc") String direction,
			@RequestParam(required=false,defaultValue = "bookId") String sortBy,		
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "10") int size
			)
	{
		
		Page<BookResponse> books = bookservice.getAllBooks(page, size, direction, sortBy);
        return ResponseEntity.status(HttpStatus.OK).body( new GlobalMessages(200, "Books retrieved successfully", books));
	}
	
	   @GetMapping("/getbookbyname")
	    public ResponseEntity<GlobalMessages> getBookByName(
	            @RequestParam String name,
	            @RequestParam(defaultValue = "asc") String direction,
	            @RequestParam(defaultValue = "0") int page,
	            @RequestParam(defaultValue = "10") int size) {
	        
	        Page<Book> books = bookservice.findBookByName(name, page, size, direction);
	        return ResponseEntity.ok(new GlobalMessages(200, "Books found", books));
	    }
	@GetMapping("/getbookbyauthor")
	public ResponseEntity<?> getBookByAuthor(
			@RequestParam String name, 
			@RequestParam(defaultValue = "asc") String direction,
			@RequestParam(defaultValue = "0") int page, 
			@RequestParam(defaultValue = "10") int size
			)
	{
		
		Page<Book> books = bookservice.findBookByAuthor(name, page, size, direction);
        return ResponseEntity.ok(new GlobalMessages(200, "Books found", books));
	}
	
	 @DeleteMapping("/deletebook")
	    public ResponseEntity<?> removeBook(@Valid @RequestBody BookDeleteDTO bookrequest) {
	        //Book deletedBook = bookservice.removeBook(bookrequest);
	        return ResponseEntity.ok(new GlobalMessages(200, "Book deleted successfully", bookservice.removeBook(bookrequest)));
	    }
	
	 @PatchMapping("/update/{id}/price")
	    public ResponseEntity<GlobalMessages> updateBookPrice(
	            @PathVariable Long id,
	            @RequestParam Double price) {
	        
	        //Book updatedBook = bookservice.updateBookPrice(id, BigDecimal.valueOf(price));
	        return ResponseEntity.ok(new GlobalMessages(200, "Price updated successfully", bookservice.updateBookPrice(id, BigDecimal.valueOf(price))));
	    }
	
	
}
