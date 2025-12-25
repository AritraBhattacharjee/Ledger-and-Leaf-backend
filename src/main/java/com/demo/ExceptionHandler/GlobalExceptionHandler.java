package com.demo.ExceptionHandler;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.demo.Messages.GlobalMessages;

@RestControllerAdvice
public class GlobalExceptionHandler {

	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> handleAnyException(Exception ex){
		return ResponseEntity.status(500).body(
	            new GlobalMessages(
	                500,
	                ex.getMessage()
	            ));
	}
}
