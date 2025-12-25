package com.demo.Messages;

import java.time.LocalDateTime;

public class GlobalMessages {
	LocalDateTime date = LocalDateTime.now();
	String Message;
	int statusCode;
	public LocalDateTime getDate() {
		return date;
	}
	
	public String getMessage() {
		return Message;
	}
	public void setMessage(String message) {
		Message = message;
	}
	public int getStatusCode() {
		return statusCode;
	}
	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}
	public GlobalMessages(int statusCode, String message) {
		super();
		this.statusCode = statusCode;
		Message = message;
	}
	
}
