package com.vimal.ticketbooking.show;

import java.time.Instant;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

// startTime is an exact moment in ISO-8601, for example "2027-01-10T08:30:00Z" (14:00 IST).
// Prices are in paise: 20000 = ₹200. The maximum, 10000000, is ₹1,00,000.
public record CreateShowRequest(
		@NotNull Long movieId,
		@NotNull Long screenId,
		@NotNull Instant startTime,
		@NotNull @PositiveOrZero @Max(10_000_000) Long regularPricePaise,
		@NotNull @PositiveOrZero @Max(10_000_000) Long premiumPricePaise) {
}
