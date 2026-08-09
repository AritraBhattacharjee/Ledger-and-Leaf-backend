package com.demo.Messages;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.*;

@JsonInclude(Include.NON_NULL)
public class GlobalMessages {
	LocalDateTime date = LocalDateTime.now();
	String Message;
	int statusCode;
	Object obj;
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
	
	public Object getObj() {
		return obj;
	}

	public void setObj(Object obj) {
		this.obj = obj;
	}

	public GlobalMessages(int statusCode, String message,Object books) {
		super();
		this.statusCode = statusCode;
		this.Message = message;
		this.obj = books;
	}
	public GlobalMessages(int statusCode, String message,Page<Object> books) {
		super();
		this.statusCode = statusCode;
		this.Message = message;
		this.obj = books;
	}
	public GlobalMessages(int statusCode, String message) {
		super();
		this.statusCode = statusCode;
		this.Message = message;
		
	}
	
}
