package com.vimal.ticketbooking.catalog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record ScreenResponse(Long id, Long venueId, String name, int totalSeats, List<Row> rows) {

	public record Row(String label, int seatCount, SeatType seatType) {
	}

	// Summarises the saved seats back into rows, in the order they were created.
	static ScreenResponse from(Screen screen, List<Seat> seats) {
		Map<String, List<Seat>> seatsByRow = new LinkedHashMap<>();
		for (Seat seat : seats) {
			seatsByRow.computeIfAbsent(seat.getRowLabel(), label -> new ArrayList<>()).add(seat);
		}

		List<Row> rows = seatsByRow.entrySet()
			.stream()
			.map(entry -> new Row(entry.getKey(), entry.getValue().size(), entry.getValue().getFirst().getSeatType()))
			.toList();

		return new ScreenResponse(screen.getId(), screen.getVenue().getId(), screen.getName(), seats.size(), rows);
	}

}
