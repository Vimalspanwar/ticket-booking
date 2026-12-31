package com.vimal.ticketbooking;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.vimal.ticketbooking.booking.Booking;
import com.vimal.ticketbooking.booking.BookingSeat;
import com.vimal.ticketbooking.booking.BookingStatus;
import com.vimal.ticketbooking.catalog.Movie;
import com.vimal.ticketbooking.catalog.Screen;
import com.vimal.ticketbooking.catalog.Seat;
import com.vimal.ticketbooking.catalog.SeatType;
import com.vimal.ticketbooking.catalog.Venue;
import com.vimal.ticketbooking.show.Show;
import com.vimal.ticketbooking.show.ShowSeat;
import com.vimal.ticketbooking.show.ShowSeatStatus;
import com.vimal.ticketbooking.user.Role;
import com.vimal.ticketbooking.user.User;

import jakarta.persistence.EntityManager;

// Hibernate's "validate" only compares tables, columns and types. This test also
// inserts a row into every table, so NOT NULL and CHECK constraints, enum names and
// created_at timestamps are exercised against a real PostgreSQL.
@DataJpaTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class EntityMappingTests {

	@Autowired
	private EntityManager entityManager;

	@Test
	void savesAndLoadsEveryEntity() {
		Instant start = Instant.parse("2027-01-10T08:30:00Z");

		User user = persist(new User("Asha", "asha@example.com", "not-a-real-hash", Role.USER));
		Venue venue = persist(new Venue("PVR Pacific", "Dehradun", "Rajpur Road"));
		Screen screen = persist(new Screen(venue, "Screen 1"));
		Seat seat = persist(new Seat(screen, "C", 7, SeatType.PREMIUM));
		Movie movie = persist(new Movie("Test Movie", "A description", "Hindi", 150, null));
		Show show = persist(new Show(movie, screen, start, start.plus(Duration.ofMinutes(165))));
		ShowSeat showSeat = persist(new ShowSeat(show, seat, 35_000));
		Booking booking = persist(new Booking(user, show, 35_000, start.minus(Duration.ofHours(1))));
		persist(new BookingSeat(booking, showSeat, 35_000));

		// Send the inserts to the database, then read everything back from it.
		entityManager.flush();
		entityManager.clear();

		Booking loadedBooking = entityManager.find(Booking.class, booking.getId());
		assertThat(loadedBooking.getStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);
		assertThat(loadedBooking.getCreatedAt()).isNotNull();
		assertThat(loadedBooking.getUser().getEmail()).isEqualTo("asha@example.com");

		ShowSeat loadedShowSeat = entityManager.find(ShowSeat.class, showSeat.getId());
		assertThat(loadedShowSeat.getStatus()).isEqualTo(ShowSeatStatus.AVAILABLE);
		assertThat(loadedShowSeat.getSeat().getSeatType()).isEqualTo(SeatType.PREMIUM);
		assertThat(loadedShowSeat.getShow().getStartTime()).isEqualTo(start);
	}

	private <T> T persist(T entity) {
		entityManager.persist(entity);
		return entity;
	}

}
