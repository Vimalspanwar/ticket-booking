package com.vimal.ticketbooking.booking;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// showSeatIds come from the seat map (GET /api/shows/{showId}/seats).
public record HoldSeatsRequest(
		@NotNull Long showId,
		@NotNull @Size(min = 1, max = BookingService.MAX_SEATS_PER_BOOKING) List<@NotNull Long> showSeatIds) {
}
