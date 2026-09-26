package com.brillio.exception;

public class ListingAlreadyExistsException extends RuntimeException {
	public ListingAlreadyExistsException(String message, Throwable cause) {
		super(message, cause);
	}
}