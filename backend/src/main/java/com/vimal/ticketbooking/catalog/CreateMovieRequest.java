package com.vimal.ticketbooking.catalog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateMovieRequest(
		@NotBlank @Size(max = 200) String title,
		@Size(max = 5000) String description,
		@NotBlank @Size(max = 50) String language,
		@NotNull @Positive @Max(600) Integer durationMinutes,
		@Size(max = 500) String posterUrl) {
}
