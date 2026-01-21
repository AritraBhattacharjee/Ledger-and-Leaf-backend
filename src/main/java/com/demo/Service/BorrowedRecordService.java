package com.demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.demo.Model.BorrowedRecord;
import com.demo.Repository.BookRepository;
import com.demo.Repository.BorrowedRecordRepository;
import com.demo.Repository.UserRepository;

@Service
public class BorrowedRecordService {

	@Autowired
	private BorrowedRecordRepository borrowedrecordRepository;
	
	@Autowired 
	private BookRepository bookRepository;
	
	@Autowired 
	private UserRepository userRepository;
	
	
	public BorrowedRecord borrowBook(@RequestBody BorrowedRecord record) {
		return borrowedrecordRepository.save(record); 
		
		
		
	}
	
	
}
