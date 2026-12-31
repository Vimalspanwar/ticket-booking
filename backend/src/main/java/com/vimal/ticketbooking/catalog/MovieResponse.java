package com.vimal.ticketbooking.catalog;

import java.time.Instant;

public record MovieResponse(Long id, String title, String description, String language, int durationMinutes,
		String posterUrl, Instant createdAt) {

	static MovieResponse from(Movie movie) {
		return new MovieResponse(movie.getId(), movie.getTitle(), movie.getDescription(), movie.getLanguage(),
				movie.getDurationMinutes(), movie.getPosterUrl(), movie.getCreatedAt());
	}

}
