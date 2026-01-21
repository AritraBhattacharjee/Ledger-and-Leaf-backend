package com.demo.Service;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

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
		int numberOfBooks = bookRepository.countBooksByName(book.getBOOK_NAME().toLowerCase());
		if (numberOfBooks == 0)
			return false;
		else
			return true;

	}

	public ResponseEntity<?> createBook(List<Book> books) {

		for (Book book : books) {
			if (isPresentBook(book) && !book.isAddBookFlag()) {

				throw new BusinessException("Book Already Exists");

			}
			// with addbookflag, we specify if the book needs to be added seperately, or new record
			// needs to be created, if book is not existing.
			if (isPresentBook(book) && book.isAddBookFlag()) {

				Book book_temp = bookRepository.searchBookByBookName(book.getBOOK_NAME().toLowerCase());
				if (book_temp == null) {
					return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new GlobalMessages(
							HttpStatus.FORBIDDEN.value(), "Book needs to be existing for addBookFlag to be true"));
				}
				bookRepository.UpdateNumberOfBook(book_temp.getBOOK_NAME());
				return ResponseEntity.status(HttpStatus.OK)
						.body(new GlobalMessages(HttpStatus.OK.value(), "Book Added Successfully"));
//				return 

			}

			book.setISBN(generateRandomISBN());
			book.setNumberOfBooksAvailable(1);
			bookRepository.save(book);

		}

		return ResponseEntity.status(201).body(new GlobalMessages(201, "Books added successfully"));

	}

	public Page<Book> getAllBooks(int page, int size) {
		Pageable pageable = PageRequest.of(page, size);
		return bookRepository.findAll(pageable);

	}

	public ResponseEntity<?> findBookByName(String name) {

		Book book = bookRepository.searchBookByBookName(name.toLowerCase());

		if (book != null)
			return ResponseEntity.status(HttpStatus.OK).body(book);

		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new GlobalMessages(HttpStatus.NOT_FOUND.value(), "Book with given name not found"));
	}

	public ResponseEntity<?> findBookByAuthor(String name, int page, int size) {
		Sort sort = Sort.by("AUTHOR").descending();

		Pageable pageable = PageRequest.of(page, size, sort);
		Page<Book> books = bookRepository.searchBookByAuthor(name.toLowerCase(), pageable);

		if (books.getTotalElements()==0) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new GlobalMessages(HttpStatus.NOT_FOUND.value(), "Books with Given author is not found"));
		}

		return ResponseEntity.status(HttpStatus.OK)
				.body(new GlobalMessages(HttpStatus.OK.value(), "Books with Given author are found", books));

	}

	public ResponseEntity<?> removeBook(Book b) {

		Book book = bookRepository.searchBookByBookName(b.getBOOK_NAME().toLowerCase());
		if (book == null || book.getNumberOfBooksAvailable() == 0) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new GlobalMessages(HttpStatus.NOT_FOUND.value(), "No book to be deleted"));
		} else {
			if (book.getTotalNumberOfBooks() > 1) {
				bookRepository.decreaseNumberOfBooks(book.getBOOK_NAME().toLowerCase());
				return ResponseEntity.status(HttpStatus.OK)
						.body(new GlobalMessages(HttpStatus.OK.value(), "Given Book is Deleted", book));
			} else {

				// have to return suitable message
				bookRepository.delete(book);
				return ResponseEntity.status(HttpStatus.OK)
						.body(new GlobalMessages(HttpStatus.OK.value(), "Given Book is Deleted", book));
			}
		}

	}

}
