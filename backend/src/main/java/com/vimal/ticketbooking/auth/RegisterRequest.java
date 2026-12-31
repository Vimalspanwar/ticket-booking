package com.vimal.ticketbooking.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// BCrypt only reads the first 72 bytes of a password, hence the maximum.
public record RegisterRequest(
		@NotBlank @Size(max = 100) String name,
		@NotBlank @Email @Size(max = 255) String email,
		@NotBlank @Size(min = 8, max = 72) String password) {

	// Strip spaces around the email before validation runs, so " a@b.com " is accepted.
	public RegisterRequest {
		email = (email == null) ? null : email.strip();
	}

}
