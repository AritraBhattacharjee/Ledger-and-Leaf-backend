package com.demo.Model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name="Books")
public class Book {
	

	@Id()
	@GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-generate ID
	Long BookID;
	@Column(name = "book_name", unique=true, nullable = false)
	String BOOK_NAME;
	@Column(name = "isbn", unique = true, nullable = false)
	String ISBN;
	@Column(name="author", nullable = false)
	String AUTHOR;
	@Column(name = "borrowedFlag")
	boolean borrowedStatusFlag = false;
	@Column(name = "yearOfPublication")
	int yearOfPublication;
	@Column(name = "NumberOfBooksAvailable")
	int NumberOfBooksAvailable;
	
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	    
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	
	@Column(name = "TotalNumberOfBooks")
    private Integer TotalNumberOfBooks = 1;
	
	@Column(name="isActive")
	private boolean isActive;
	
	private boolean addBookFlag;
	
	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}

	
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Integer getTotalNumberOfBooks() {
		return TotalNumberOfBooks;
	}

	public void setTotalNumberOfBooks(Integer totalNumberOfBooks) {
		TotalNumberOfBooks = totalNumberOfBooks;
	}
	
	
	 @PrePersist
	 protected void onCreate() {
	        createdAt = LocalDateTime.now();
	        updatedAt = LocalDateTime.now();
	        // Initialize available copies if not set
	        if (NumberOfBooksAvailable ==0) {
	        	NumberOfBooksAvailable = TotalNumberOfBooks != null ? TotalNumberOfBooks : 1;
	        }
	    }
	    
	    @PreUpdate
	    protected void onUpdate() {
	        updatedAt = LocalDateTime.now();
	    }
	
	
	
	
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

	public boolean isAddBookFlag() {
		return addBookFlag;
	}

	public void setAddBookFlag(boolean addBookFlag) {
		this.addBookFlag = addBookFlag;
	}
	
//	public void deepCopy(Book book) {
//		this.AUTHOR = book.AUTHOR;
//		this.BOOK_NAME=book.BOOK_NAME;
//		this.ISBN=book.ISBN;
//		
//	}
	
}
