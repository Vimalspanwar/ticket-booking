package com.vimal.ticketbooking.common;

// The request breaks a rule that the field annotations can't express, for example
// two rows with the same label. Mapped to 400.
public class BadRequestException extends RuntimeException {

	public BadRequestException(String message) {
		super(message);
	}

}
