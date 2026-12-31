package com.vimal.ticketbooking.common;

// A requested record doesn't exist. Mapped to 404.
public class NotFoundException extends RuntimeException {

	public NotFoundException(String message) {
		super(message);
	}

}
