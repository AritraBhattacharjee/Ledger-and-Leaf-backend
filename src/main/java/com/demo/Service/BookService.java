package com.demo.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.demo.DTO.BookDeleteDTO;
import com.demo.DTO.BookResponse;
import com.demo.ExceptionHandler.BusinessException;
import com.demo.Messages.GlobalMessages;
import com.demo.Model.Book;
import com.demo.Repository.BookRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class BookService {

	@Autowired
	private BookRepository bookRepository;

	public static String generateRandomISBN() {
		// Generate random digits for the first 9 positions
		int L1 = (int) (Math.random() * 10);
		int L2 = (int) (Math.random() * 10);
		int B1 = (int) (Math.random() * 10);
		int B2 = (int) (Math.random() * 10);
		int B3 = (int) (Math.random() * 10);
		int V1 = (int) (Math.random() * 10);
		int V2 = (int) (Math.random() * 10);
		int V3 = (int) (Math.random() * 10);
		int V4 = (int) (Math.random() * 10);

		// Ensure L1L2 is not 00
		if (L1 == 0 && L2 == 0) {
			L2 = 1;
		}

		// Ensure B1B2B3 is at least 100
		if (B1 == 0) {
			B1 = 1;
		}

		// Ensure V1V2V3V4 is not 0000
		if (V1 == 0 && V2 == 0 && V3 == 0 && V4 == 0) {
			V4 = 1;
		}

		// Calculate the check digit using the ISBN-10 formula
		int sum = 10 * L1 + 9 * L2 + 8 * B1 + 7 * B2 + 6 * B3 + 5 * V1 + 4 * V2 + 3 * V3 + 2 * V4;
		int checkDigit = 11 - (sum % 11);

		// Handle the case where check digit is 10 (represented by 'X')
		String checksum = (checkDigit == 10) ? "X" : String.valueOf(checkDigit);

		// Return the full ISBN-10 number
		return String.format("%d%d-%d%d%d-%d%d%d%d-%s", L1, L2, B1, B2, B3, V1, V2, V3, V4, checksum);
	}

	public boolean isPresentBook(Book book) {
		int numberOfBooks = bookRepository.countBooksByNameContaining(book.getBookName().toLowerCase());
		if (numberOfBooks == 0)
			return false;
		else
			return true;

	}

	

	 public List<Book> createBook(List<Book> books) {
	        List<Book> createdBooks = new ArrayList<>();
	        
	        for (Book book : books) {
	            validateBookForCreation(book);
	            
	            if (isPresentBook(book) && book.isAddBookFlag()) {
	                Book existingBook = bookRepository.findBookByExactName(book.getBookName().toLowerCase());
	                if (existingBook == null) {
	                    throw new BusinessException("Book needs to be existing for addBookFlag to be true");
	                }
	                
	                existingBook.setTotalNumberOfBooks(existingBook.getTotalNumberOfBooks() + 1);
	                existingBook.setNumberOfBooksAvailable(existingBook.getNumberOfBooksAvailable() + 1);
	                existingBook.setUpdatedAt(LocalDateTime.now());
	                
	                createdBooks.add(bookRepository.save(existingBook));
	                continue;
	            }
	            
	            // Create new book
	            if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
	                book.setIsbn(generateRandomISBN());
	            }
	            
	            if (book.getNumberOfBooksAvailable() <= 0) {
	                book.setNumberOfBooksAvailable(book.getTotalNumberOfBooks() != null ? 
	                        book.getTotalNumberOfBooks() : 1);
	            }
	            
	            book.setActive(true);
	            createdBooks.add(bookRepository.save(book));
	        }
	      
	        return createdBooks;
	    }
	 private void validateBookForCreation(Book book) {
	        if (book.getBookName() == null || book.getBookName().trim().isEmpty()) {
	            throw new BusinessException("Book name is required");
	        }
	        
	        if (isPresentBook(book) && !book.isAddBookFlag()) {
	            throw new BusinessException("Book '" + book.getBookName() + "' already exists. Use addBookFlag=true to add more copies.");
	        }
	    }
	 public Page<BookResponse> getAllBooks(int page, int size, String direction, String sortBy) {
	        validatePaginationParams(page, size);
	        
	        Sort sort = direction.equalsIgnoreCase("desc")
	                ? Sort.by(sortBy).descending()
	                : Sort.by(sortBy).ascending();
	        
	        Pageable pageable = PageRequest.of(page, size, sort);
	        Page<Book> resultset = bookRepository.findAll(pageable);
	        
	        if (resultset.getTotalPages() < page) {
	            throw new BusinessException("No more records to show. Requested page " + page + 
	                                      " but only " + resultset.getTotalPages() + " pages available");
	        }
	        Page<BookResponse> responsePage = resultset.map(book -> new BookResponse(book));
	        return responsePage;
	    }

	 public Page<Book> findBookByName(String name, int page, int size, String direction) {
	        validateSearchParams(name, page, size);
	        
	        Sort sort = direction.equalsIgnoreCase("desc")
	                ? Sort.by("bookName").descending()
	                : Sort.by("bookName").ascending();
	        
	        Pageable pageable = PageRequest.of(page, size, sort);
	        Page<Book> books = bookRepository.findBooksByNameContaining(name.toLowerCase(), pageable);

	        if (!books.hasContent()) {
	            throw new BusinessException("No books found with name containing: " + name);
	        }

	        return books;
	    }
	 
	 
	 public Page<Book> findBookByAuthor(String name, int page, int size, String direction) {
	        validateSearchParams(name, page, size);
	        
	        Sort sort = direction.equalsIgnoreCase("desc")
	                ? Sort.by("author").descending()
	                : Sort.by("author").ascending();
	        
	        Pageable pageable = PageRequest.of(page, size, sort);
	        Page<Book> books = bookRepository.findBooksByAuthorContaining(name.toLowerCase(), pageable);

	        if (books.getTotalElements() == 0) {
	            throw new BusinessException("No books found with author containing: " + name);
	        }

	        return books;
	    }
	public ResponseEntity<?> removeBook(BookDeleteDTO b) {
			validateDeleteRequest(b);
	        if (b.getBookName() == null || b.getBookName().trim().isEmpty()) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                    .body(new GlobalMessages(HttpStatus.BAD_REQUEST.value(), 
	                            "Book name is required for deletion"));
	        }
	        
	        // ✅ USING JPA FIND METHOD
	        Book book = bookRepository.findBookByExactName(b.getBookName().toLowerCase());
	        
	        if (book == null || !book.isActive()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                    .body(new GlobalMessages(HttpStatus.NOT_FOUND.value(), 
	                            "Book not found or already deleted"));
	        }
	        
	        if (book.getNumberOfBooksAvailable() == 0) {
	            return ResponseEntity.status(HttpStatus.CONFLICT)
	                    .body(new GlobalMessages(HttpStatus.CONFLICT.value(), 
	                            "Cannot delete book while copies are borrowed"));
	        }
	        
	        // ✅ SOFT DELETE - NO CUSTOM QUERY NEEDED
	        if (book.getTotalNumberOfBooks() > 1) {
	            // Reduce count instead of deleting - JPA HANDLES UPDATE
	            book.setTotalNumberOfBooks(book.getTotalNumberOfBooks() - 1);
	            book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() - 1);
	            book.setUpdatedAt(LocalDateTime.now());
	            
	            if (book.getTotalNumberOfBooks() <= 0) {
	                book.setActive(false);
	            }
	            
	            bookRepository.save(book);
	            
	            return ResponseEntity.status(HttpStatus.OK)
	                    .body(new GlobalMessages(HttpStatus.OK.value(), 
	                            "One copy removed successfully. Remaining copies: " + book.getTotalNumberOfBooks(), 
	                            book));
	        } else {
	            // Last copy - soft delete
	            book.setActive(false);
	            book.setNumberOfBooksAvailable(0);
	            book.setUpdatedAt(LocalDateTime.now());
	            
	            bookRepository.save(book);
	            
	            return ResponseEntity.status(HttpStatus.OK)
	                    .body(new GlobalMessages(HttpStatus.OK.value(), 
	                            "Book marked as inactive (soft delete)", 
	                            book));
	        }
	    }
	public ResponseEntity<?> updateBookPrice(Long bookId, BigDecimal newPrice) {
		validatePriceUpdate(bookId,newPrice);
        if (newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Price cannot be negative");
        }
        
        // ✅ USING JPA FINDBYID
        Optional<Book> optionalBook = bookRepository.findById(bookId);
        
        if (optionalBook.isEmpty() || !optionalBook.get().isActive()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new GlobalMessages(HttpStatus.NOT_FOUND.value(), 
                            "Book not found or is inactive"));
        }
        
        Book book = optionalBook.get();
        book.setPrice(newPrice);
        book.setUpdatedAt(LocalDateTime.now());
        
        // ✅ SAVE TRIGGERS UPDATE AUTOMATICALLY
        Book updatedBook = bookRepository.save(book);
        
        return ResponseEntity.status(HttpStatus.OK)
                .body(new GlobalMessages(HttpStatus.OK.value(), 
                        "Book price updated successfully", 
                        updatedBook));
    }
	 private void validatePaginationParams(int page, int size) {
	        if (page < 0) {
	            throw new BusinessException("Page number cannot be negative: " + page);
	        }
	        if (size < 1) {
	            throw new BusinessException("Page size must be at least 1: " + size);
	        }
	        if (size > 100) {
	            throw new BusinessException("Page size cannot exceed 100: " + size);
	        }
	    }

	    private void validateSearchParams(String searchTerm, int page, int size) {
	        if (searchTerm == null || searchTerm.trim().isEmpty()) {
	            throw new BusinessException("Search term cannot be empty");
	        }
	        validatePaginationParams(page, size);
	    }

	    private void validateDeleteRequest(BookDeleteDTO deleteRequest) {
	        if (deleteRequest == null) {
	            throw new BusinessException("Delete request cannot be null");
	        }
	        if (deleteRequest.getBookName() == null || deleteRequest.getBookName().trim().isEmpty()) {
	            throw new BusinessException("Book name is required for deletion");
	        }
	    }

	    private void validatePriceUpdate(Long bookId, BigDecimal newPrice) {
	        if (bookId == null) {
	            throw new BusinessException("Book ID cannot be null");
	        }
	        if (newPrice == null) {
	            throw new BusinessException("Price cannot be null");
	        }
	        if (newPrice.compareTo(BigDecimal.ZERO) < 0) {
	            throw new BusinessException("Price cannot be negative: " + newPrice);
	        }
	        if (newPrice.compareTo(new BigDecimal("100000")) > 0) {
	            throw new BusinessException("Price exceeds maximum limit of 100,000: " + newPrice);
	        }
	    }
	public void decreaseBookCopies(String bookName) {
        Book book = bookRepository.findBookByExactName(bookName.toLowerCase());
        if (book == null) {
            throw new BusinessException("Book not found: " + bookName);
        }
        
        if (book.getTotalNumberOfBooks() <= 0) {
            throw new BusinessException("No copies left to decrease");
        }
        
        book.setTotalNumberOfBooks(book.getTotalNumberOfBooks() - 1);
        book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() - 1);
        book.setUpdatedAt(LocalDateTime.now());
        
        bookRepository.save(book);
    }
    

    @Transactional
    public void increaseBookCopies(String bookName) {
        Book book = bookRepository.findBookByExactName(bookName.toLowerCase());
        if (book == null) {
            throw new BusinessException("Book not found: " + bookName);
        }
        
        book.setTotalNumberOfBooks(book.getTotalNumberOfBooks() + 1);
        book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() + 1);
        book.setUpdatedAt(LocalDateTime.now());
        
        bookRepository.save(book);
    }

}
