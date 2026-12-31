package com.vimal.ticketbooking.catalog;

import java.time.Instant;

public record VenueResponse(Long id, String name, String city, String address, Instant createdAt) {

	static VenueResponse from(Venue venue) {
		return new VenueResponse(venue.getId(), venue.getName(), venue.getCity(), venue.getAddress(),
				venue.getCreatedAt());
	}

}
