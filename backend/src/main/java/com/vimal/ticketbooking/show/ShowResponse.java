package com.vimal.ticketbooking.show;

import java.time.Instant;

import com.vimal.ticketbooking.catalog.Movie;
import com.vimal.ticketbooking.catalog.Screen;
import com.vimal.ticketbooking.catalog.Venue;

// Used by the show list, the show details and admin show creation.
// Times are UTC; the frontend converts them to IST for display.
public record ShowResponse(Long id, Instant startTime, Instant endTime, MovieSummary movie, VenueSummary venue,
		ScreenSummary screen) {

	public record MovieSummary(Long id, String title, String language, int durationMinutes, String posterUrl) {
	}

	public record VenueSummary(Long id, String name, String city, String address) {
	}

	public record ScreenSummary(Long id, String name) {
	}

	// Reads the show's movie, screen and venue, so load them in the same query (JOIN FETCH),
	// or each show triggers extra queries.
	static ShowResponse from(Show show) {
		Movie movie = show.getMovie();
		Screen screen = show.getScreen();
		Venue venue = screen.getVenue();
		return new ShowResponse(show.getId(), show.getStartTime(), show.getEndTime(),
				new MovieSummary(movie.getId(), movie.getTitle(), movie.getLanguage(), movie.getDurationMinutes(),
						movie.getPosterUrl()),
				new VenueSummary(venue.getId(), venue.getName(), venue.getCity(), venue.getAddress()),
				new ScreenSummary(screen.getId(), screen.getName()));
	}

}
