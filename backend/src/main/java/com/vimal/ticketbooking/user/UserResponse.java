package com.vimal.ticketbooking.user;

import java.time.Instant;

// What the API shows about a user. The password hash never leaves the server.
public record UserResponse(Long id, String name, String email, Role role, Instant createdAt) {

	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt());
	}

}
