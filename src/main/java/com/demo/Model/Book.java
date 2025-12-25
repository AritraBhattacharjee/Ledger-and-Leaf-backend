package com.demo.Model;

import jakarta.persistence.*;

@Entity
@Table(name="Books")
public class Book {
	

	@Id()
	@GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-generate ID
	Long BookID;
	@Column(name = "book_name", nullable = false)
	String BOOK_NAME;
	@Column(name = "isbn", unique = true, nullable = false)
	String ISBN;
	@Column(name="author", unique = true, nullable = false)
	String AUTHOR;
	@Column(name = "borrowedFlag")
	boolean borrowedStatusFlag = false;
	
	@Column(name = "yearOfPublication")
	int yearOfPublication;
	@Column(name = "NumberOfBooksAvailable")
	int NumberOfBooksAvailable;
	public Long getBookID() {
		return BookID;
	}
	public void setBookID(Long bookID) {
		BookID = bookID;
	}
	public String getBOOK_NAME() {
		return BOOK_NAME;
	}
	public void setBOOK_NAME(String bOOK_NAME) {
		BOOK_NAME = bOOK_NAME;
	}
	public String getISBN() {
		return ISBN;
	}
	public void setISBN(String iSBN) {
		ISBN = iSBN;
	}
	public String getAUTHOR() {
		return AUTHOR;
	}
	public void setAUTHOR(String aUTHOR) {
		AUTHOR = aUTHOR;
	}
	public boolean isBorrowedStatusFlag() {
		return borrowedStatusFlag;
	}
	public void setBorrowedStatusFlag(boolean borrowedStatusFlag) {
		this.borrowedStatusFlag = borrowedStatusFlag;
	}

	public int getYearOfPublication() {
		return yearOfPublication;
	}
	public void setYearOfPublication(int yearOfPublication) {
		this.yearOfPublication = yearOfPublication;
	}
	public int getNumberOfBooksAvailable() {
		return NumberOfBooksAvailable;
	}
	public void setNumberOfBooksAvailable(int numberOfBooksAvailable) {
		NumberOfBooksAvailable = numberOfBooksAvailable;
	}
	
//	public void deepCopy(Book book) {
//		this.AUTHOR = book.AUTHOR;
//		this.BOOK_NAME=book.BOOK_NAME;
//		this.ISBN=book.ISBN;
//		
//	}
	
}
