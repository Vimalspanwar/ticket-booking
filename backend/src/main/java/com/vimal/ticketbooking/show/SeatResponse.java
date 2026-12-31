package com.vimal.ticketbooking.show;

import com.vimal.ticketbooking.catalog.SeatType;

// One seat in the seat map. Send showSeatId back when holding seats.
public record SeatResponse(Long showSeatId, String row, int number, SeatType type, long pricePaise,
		ShowSeatStatus status) {
}
