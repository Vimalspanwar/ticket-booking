package com.vimal.ticketbooking.common;

// The request is valid but clashes with the current state, for example a duplicate name.
// Mapped to 409. Subclasses can set a more specific title for the response.
public class ConflictException extends RuntimeException {

	private final String title;

	public ConflictException(String message) {
		this("Conflict", message);
	}

	protected ConflictException(String title, String message) {
		super(message);
		this.title = title;
	}

	public String getTitle() {
		return title;
	}

}
