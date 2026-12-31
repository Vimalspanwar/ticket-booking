package com.vimal.ticketbooking.catalog;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// A screen and its seat layout. Each row gets seats numbered 1 to seatCount.
public record CreateScreenRequest(
		@NotBlank @Size(max = 50) String name,
		@NotEmpty @Size(max = 26) List<@NotNull @Valid Row> rows) {

	public record Row(
			@NotBlank @Size(max = 3) String label,
			@NotNull @Positive @Max(50) Integer seatCount,
			@NotNull SeatType seatType) {
	}

}
