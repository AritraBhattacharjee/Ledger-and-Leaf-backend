package com.demo.Model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.*;

@Entity
@Table(name="books")
public class Book {
    
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private Long bookId;
    
    @NotBlank(message = "Book name is required")
    @Size(min = 1, max = 200, message = "Book name must be between 1 and 200 characters")
    @Column(name = "book_name", unique=true, nullable = false)
    private String bookName;
    

    @Pattern(
            regexp = "^(?:97(?:8|9)-\\d{1,5}-\\d{1,7}-\\d{1,7}-\\d|97(?:8|9)\\d{10})$",
            message = "Invalid ISBN-13 format. Example: 978-0-306-40615-7"
        )
    @Column(name = "isbn", unique = true, nullable = false)
    private String isbn;
    
    @NotBlank(message = "Author name is required")
    @Size(min = 2, max = 100, message = "Author name must be between 2 and 100 characters")
    @Column(name="author", nullable = false)
    private String author;
    
    @Column(name = "borrowed_flag")
    private boolean borrowedStatusFlag = false;
    
    @Min(value = 1000, message = "Year of publication must be after 1000")
    @Max(value = 2100, message = "Year of publication is unrealistically far in the future")
    @Column(name = "year_of_publication")
    private int yearOfPublication;
    
    @Min(value = 0, message = "Number of books available cannot be negative")
    @Column(name = "number_of_books_available")
    private int numberOfBooksAvailable;
    
    @PositiveOrZero(message = "Price cannot be negative")
    @Digits(integer = 6, fraction = 2, message = "Price must have up to 6 integer digits and 2 decimal digits")
    @Column(name = "price", precision = 8, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
        
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Min(value = 1, message = "Total number of books must be at least 1")
    @Column(name = "total_number_of_books")
    private Integer totalNumberOfBooks = 1;
    
    @Column(name="is_active")
    private boolean isActive = true;
    
    @Column(name="genre")
    @Size(max = 50, message = "Genre cannot exceed 50 characters")
    private String genre;
    
    @Column(name="publisher")
    @Size(max = 100, message = "Publisher name cannot exceed 100 characters")
    private String publisher;
    
    @Transient // Not persisted in database
    private boolean addBookFlag;
    
    @Version
    @Column(name = "version")
    private Long version;
    
    // Relationships
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<BorrowRecord> borrowRecords = new ArrayList<>();
    
    // Constructors
    public Book() {}
    
    public Book(String bookName, String author, String isbn, int yearOfPublication, BigDecimal price) {
        this.bookName = bookName;
        this.author = author;
        this.isbn = isbn;
        this.yearOfPublication = yearOfPublication;
        this.price = price;
    }
    
    // Getters and Setters (updated with price)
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
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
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
        return numberOfBooksAvailable;
    }
    
    public void setNumberOfBooksAvailable(int numberOfBooksAvailable) {
        this.numberOfBooksAvailable = numberOfBooksAvailable;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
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
        return totalNumberOfBooks;
    }
    
    public void setTotalNumberOfBooks(Integer totalNumberOfBooks) {
        this.totalNumberOfBooks = totalNumberOfBooks;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }
    
    public String getGenre() {
        return genre;
    }
    
    public void setGenre(String genre) {
        this.genre = genre;
    }
    
    public String getPublisher() {
        return publisher;
    }
    
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }
    
    public boolean isAddBookFlag() {
        return addBookFlag;
    }
    
    public void setAddBookFlag(boolean addBookFlag) {
        this.addBookFlag = addBookFlag;
    }
    
    public Long getVersion() {
        return version;
    }
    
    public void setVersion(Long version) {
        this.version = version;
    }
    /*
    public List<BorrowRecord> getBorrowRecords() {
        return borrowRecords;
    }
    
    public void setBorrowRecords(List<BorrowRecord> borrowRecords) {
        this.borrowRecords = borrowRecords;
    }
    */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        isActive = true;
        // Year of publication cannot be greater that the current year
        if (yearOfPublication > Year.now().getValue()) {
            throw new IllegalArgumentException(
                "Year of publication cannot be in the future: " + yearOfPublication);
        }
        // Initialize available copies if not set
        if (numberOfBooksAvailable <= 0) {
            numberOfBooksAvailable = totalNumberOfBooks != null ? totalNumberOfBooks : 1;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

	
}