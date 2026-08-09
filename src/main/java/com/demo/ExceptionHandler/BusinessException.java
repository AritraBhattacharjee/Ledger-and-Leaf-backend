package com.demo.ExceptionHandler;

public class BusinessException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6428756650169658623L;

	public BusinessException(String message) {
		super(message);
	}
}
