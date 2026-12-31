package com.vimal.ticketbooking.common;

// The request is valid but clashes with the current state, for example a duplicate name.
// Mapped to 409.
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}

}
