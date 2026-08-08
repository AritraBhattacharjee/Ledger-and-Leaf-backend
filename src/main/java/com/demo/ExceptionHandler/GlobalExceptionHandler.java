package com.demo.ExceptionHandler;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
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
	@ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new GlobalMessages(500,"Insufficient Priviledge to Access this route",ex.getMessage()));
    }
}
