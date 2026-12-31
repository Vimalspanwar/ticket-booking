package com.vimal.ticketbooking.booking;

import java.time.Instant;
import java.util.List;

public record BookingResponse(Long bookingId, BookingStatus status, Instant expiresAt, long totalPaise,
		List<BookedSeat> seats) {

	public record BookedSeat(String row, int number, long pricePaise) {
	}

}
