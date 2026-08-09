package com.demo.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.demo.DTO.BookDeleteDTO;
import com.demo.DTO.BookResponse;
import com.demo.ExceptionHandler.BusinessException;
import com.demo.Model.Book;
import com.demo.Repository.BookRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ReservationService reservationService;

    public static String generateRandomISBN() {
        StringBuilder digits = new StringBuilder("978");
        for (int i = 0; i < 9; i++) {
            digits.append((int) (Math.random() * 10));
        }

        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            int digit = Character.getNumericValue(digits.charAt(i));
            sum += (i % 2 == 0) ? digit : digit * 3;
        }

        int checkDigit = (10 - (sum % 10)) % 10;
        digits.append(checkDigit);

        return String.format("%s-%s-%s-%s-%s",
            digits.substring(0, 3),
            digits.substring(3, 4),
            digits.substring(4, 7),
            digits.substring(7, 12),
            digits.substring(12));
    }

    public boolean isPresentBook(Book book) {
        return bookRepository.findByBookNameIgnoreCase(book.getBookName()).isPresent();
    }

    public List<Book> createBook(List<Book> books) {
        List<Book> createdBooks = new ArrayList<>();

        for (Book book : books) {
            validateBookForCreation(book);

            if (book.isAddBookFlag()) {
                Book existingBook = bookRepository.findByBookNameIgnoreCase(book.getBookName())
                    .orElseThrow(() -> new BusinessException("Book needs to be existing for addBookFlag to be true"));

                existingBook.setTotalNumberOfBooks(existingBook.getTotalNumberOfBooks() + 1);
                existingBook.setNumberOfBooksAvailable(existingBook.getNumberOfBooksAvailable() + 1);
                existingBook.setUpdatedAt(LocalDateTime.now());

                Book savedRestock = bookRepository.save(existingBook);

                // A copy just became available outside the normal return/expiry
                // flow - if anyone is queued for this title, notify them now
                // instead of leaving the copy unclaimed until an unrelated
                // return happens to trigger the check.
                try {
                    reservationService.processReturnAndNotifyQueue(savedRestock);
                } catch (Exception ex) {
                    // Never let a notification hiccup fail the restock itself.
                    System.out.println("Queue notification skipped for '" + savedRestock.getBookName()
                        + "': " + ex.getMessage());
                }

                createdBooks.add(savedRestock);
                continue;
            }

            if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
                book.setIsbn(generateRandomISBN());
            }

            if (book.getNumberOfBooksAvailable() <= 0) {
                book.setNumberOfBooksAvailable(book.getTotalNumberOfBooks() != null
                    ? book.getTotalNumberOfBooks()
                    : 1);
            }

            book.setActive(true);
            createdBooks.add(bookRepository.save(book));
        }

        return createdBooks;
    }

    public Page<BookResponse> getAllBooks(int page, int size, String direction, String sortBy) {
        validatePaginationParams(page, size);

        Sort sort = direction.equalsIgnoreCase("desc")
            ? Sort.by(sortBy).descending()
            : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Book> resultset = bookRepository.findAll(pageable);
        if (resultset.getTotalPages() < page) {
            throw new BusinessException("No more records to show. Requested page " + page
                + " but only " + resultset.getTotalPages() + " pages available");
        }

        return resultset.map(BookResponse::new);
    }

    public Page<Book> findBookByName(String name, int page, int size, String direction) {
        validateSearchParams(name, page, size);

        Sort sort = direction.equalsIgnoreCase("desc")
            ? Sort.by("bookName").descending()
            : Sort.by("bookName").ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Book> books = bookRepository.findBooksByNameContaining(name, pageable);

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
        Page<Book> books = bookRepository.findBooksByAuthorContaining(name, pageable);

        if (books.getTotalElements() == 0) {
            throw new BusinessException("No books found with author containing: " + name);
        }

        return books;
    }

    public BookResponse removeBook(BookDeleteDTO deleteRequest) {
        validateDeleteRequest(deleteRequest);

        Book book = bookRepository.findByBookNameIgnoreCase(deleteRequest.getBookName())
            .orElseThrow(() -> new BusinessException("Book not found or already deleted"));

        if (!book.isActive()) {
            throw new BusinessException("Book not found or already deleted");
        }

        if (book.getNumberOfBooksAvailable() == 0) {
            throw new BusinessException("Cannot delete book while copies are borrowed");
        }

        if (book.getTotalNumberOfBooks() > 1) {
            book.setTotalNumberOfBooks(book.getTotalNumberOfBooks() - 1);
            book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() - 1);
            book.setUpdatedAt(LocalDateTime.now());

            if (book.getTotalNumberOfBooks() <= 0) {
                book.setActive(false);
            }
        } else {
            book.setActive(false);
            book.setNumberOfBooksAvailable(0);
            book.setUpdatedAt(LocalDateTime.now());
        }

        return new BookResponse(bookRepository.save(book));
    }

    public BookResponse updateBookPrice(Long bookId, BigDecimal newPrice) {
        validatePriceUpdate(bookId, newPrice);

        Optional<Book> optionalBook = bookRepository.findById(bookId);

        if (optionalBook.isEmpty() || !optionalBook.get().isActive()) {
            throw new BusinessException("Book not found or is inactive");
        }

        Book book = optionalBook.get();
        book.setPrice(newPrice);
        book.setUpdatedAt(LocalDateTime.now());

        return new BookResponse(bookRepository.save(book));
    }

    public void decreaseBookCopies(String bookName) {
        Book book = bookRepository.findByBookNameIgnoreCase(bookName)
            .orElseThrow(() -> new BusinessException("Book not found: " + bookName));

        if (book.getTotalNumberOfBooks() <= 0 || book.getNumberOfBooksAvailable() <= 0) {
            throw new BusinessException("No copies left to decrease");
        }

        book.setTotalNumberOfBooks(book.getTotalNumberOfBooks() - 1);
        book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() - 1);
        book.setUpdatedAt(LocalDateTime.now());

        bookRepository.save(book);
    }

    public void increaseBookCopies(String bookName) {
        Book book = bookRepository.findByBookNameIgnoreCase(bookName)
            .orElseThrow(() -> new BusinessException("Book not found: " + bookName));

        book.setTotalNumberOfBooks(book.getTotalNumberOfBooks() + 1);
        book.setNumberOfBooksAvailable(book.getNumberOfBooksAvailable() + 1);
        book.setUpdatedAt(LocalDateTime.now());

        bookRepository.save(book);
    }

    private void validateBookForCreation(Book book) {
        if (book.getBookName() == null || book.getBookName().trim().isEmpty()) {
            throw new BusinessException("Book name is required");
        }

        if (isPresentBook(book) && !book.isAddBookFlag()) {
            throw new BusinessException("Book '" + book.getBookName()
                + "' already exists. Use addBookFlag=true to add more copies.");
        }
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
}
