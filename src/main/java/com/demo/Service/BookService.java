package com.demo.Service;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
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
	private  BookRepository bookRepository;
	private Map<Integer,Book> bookStore = new HashMap<>();
//	private int id;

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
	
	
	public ResponseEntity<?> createBook(List<Book> books) {
		
		for(Book book : books) {
			if (book.getBOOK_NAME().equalsIgnoreCase("test")) {
			    throw new BusinessException("Test books are not allowed");
			}
		
			book.setISBN(generateRandomISBN());
			book.setNumberOfBooksAvailable(1);
			bookRepository.save(book);
			
			
			
		}
		
		return  ResponseEntity.status(201).body(
		        new GlobalMessages(
		                201,
		                "Books added successfully"
		            )
		        );
	
	}
	public List<Book> getAllBooks(){
		
		return bookRepository.findAll();
		
	}
	public ResponseEntity<?> findBookByName(String name) {
		
		for (Map.Entry<Integer, Book> entry : bookStore.entrySet()) {
			Book b = entry.getValue();
			if(b.getBOOK_NAME().compareTo(name) == 0) {
				
				return ResponseEntity.status(HttpStatus.OK).body(b);
			}
		}
		
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Book not Found");
	}
}
