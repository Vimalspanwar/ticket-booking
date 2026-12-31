package com.vimal.ticketbooking.auth;

import java.time.Instant;

// Send the token back as "Authorization: Bearer <accessToken>".
public record LoginResponse(String accessToken, String tokenType, Instant expiresAt) {
}
