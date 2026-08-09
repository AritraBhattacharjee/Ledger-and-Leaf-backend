package com.demo.DTO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.demo.Model.Book;
//import com.demo.Model.User;

public class BookResponse {

	private Long bookId;
	private String bookName;
	private String author;
	private int yearOfPublication;
	private int numberOfBooksAvailable;

	private BigDecimal price;
	public BookResponse() {}
	public BookResponse(Book book) {
		this.bookId = book.getBookId();
		this.bookName = book.getBookName();
		this.author=book.getAuthor();
		this.yearOfPublication=book.getYearOfPublication();
		this.price=book.getPrice();	
		this.numberOfBooksAvailable = book.getNumberOfBooksAvailable();
	}
	
	public List<BookResponse> BookResponses(List<Book> books) {
		List<BookResponse> response= new ArrayList<BookResponse>();
		for(Book book :books) {
			BookResponse temp = new BookResponse();
			temp.bookId = book.getBookId();
			temp.bookName = book.getBookName();
			temp.author = book.getAuthor();
			temp.yearOfPublication = book.getYearOfPublication();
			temp.price=book.getPrice();
			temp.numberOfBooksAvailable=book.getNumberOfBooksAvailable();
			response.add(temp);
		}
		return response;
	}
	public Long getBookId() {
		return bookId;
	}
	public void setBookId(Long bookId) {
		this.bookId = bookId;
	}
	public String getBookName() {
		return bookName;
	}
	public void setBookName(String bookName) {
		this.bookName = bookName;
	}
	public String getAuthor() {
		return author;
	}
	public void setAuthor(String author) {
		this.author = author;
	}
	public int getYearOfPublication() {
		return yearOfPublication;
	}
	public void setYearOfPublication(int yearOfPublication) {
		this.yearOfPublication = yearOfPublication;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}
	
	public int getNumberOfBooksAvailable() {
		return numberOfBooksAvailable;
	}
	public void setNumberOfBooksAvailable(int numberOfBooksAvailable) {
		this.numberOfBooksAvailable = numberOfBooksAvailable;
	}

	
	
}
