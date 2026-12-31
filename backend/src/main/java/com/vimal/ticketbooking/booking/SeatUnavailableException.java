package com.vimal.ticketbooking.booking;

import com.vimal.ticketbooking.common.ConflictException;

// Someone else holds or has booked at least one of the requested seats. Mapped to 409.
// A RuntimeException, so throwing it rolls back the whole @Transactional hold.
public class SeatUnavailableException extends ConflictException {

	public SeatUnavailableException() {
		super("Seats unavailable", "One or more selected seats were just taken. Refresh the seat map.");
	}

}
