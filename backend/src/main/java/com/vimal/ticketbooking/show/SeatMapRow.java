package com.vimal.ticketbooking.show;

import java.time.Instant;

import com.vimal.ticketbooking.catalog.SeatType;

// One row of the seat map query, before expired holds are turned into AVAILABLE.
public record SeatMapRow(Long showSeatId, String rowLabel, int seatNumber, SeatType seatType, long pricePaise,
		ShowSeatStatus status, Instant holdExpiresAt) {
}
