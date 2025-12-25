package com.demo.Controller;

import com.demo.Model.Book;
import com.demo.Service.*;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
	public ResponseEntity<?> addBooks(@RequestBody List<Book> books)
	{
		for(Book book : books) {
			System.out.println(book.getBOOK_NAME());
			
		}
		return bookservice.createBook(books);
		
	}
	@GetMapping("/listbooks")
	public ResponseEntity<List<Book>> ListAllBooks()
	{
		return ResponseEntity.ok().body(bookservice.getAllBooks());
	}
	
	@GetMapping("/getbookbyname")
	public ResponseEntity<?> getBookByName(@RequestParam String name){
		
		return bookservice.findBookByName(name);
	}
}
