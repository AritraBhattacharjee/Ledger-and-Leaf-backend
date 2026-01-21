package com.demo.Controller;

import com.demo.Model.Book;
import com.demo.Service.*;

import java.util.List;

import org.springframework.data.domain.Page;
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
	public ResponseEntity<?> addBooks(@RequestBody List<Book> books)
	{
	
		return bookservice.createBook(books);
		
	}
	@GetMapping("/listAllBooks")
	public ResponseEntity<Page<Book>> ListAllBooks(@RequestParam int page, @RequestParam int size)
	{
		// have to handle not found cases
		return ResponseEntity.ok().body(bookservice.getAllBooks(page,size));
	}
	
	@GetMapping("/getbookbyname")
	public ResponseEntity<?> getBookByName(@RequestParam String name){
		
		return bookservice.findBookByName(name);
	}
	@GetMapping("/getbookbyauthor")
	public ResponseEntity<?> getBookByAuthor(@RequestParam String name, @RequestParam int page, @RequestParam int size){
		
		return bookservice.findBookByAuthor(name,page,size);
	}
	
	@DeleteMapping("/deletebook")
	public ResponseEntity<?> removeBook(@RequestBody Book book){
		
		return bookservice.removeBook(book);
		
	}
	
	@PatchMapping("/update/updatePrice/{price}")
	public ResponseEntity<?> updateBook(@PathVariable Double price){
		return null;
		
	}
	
	
}
