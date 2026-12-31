package com.vimal.ticketbooking.booking;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import com.vimal.ticketbooking.TestcontainersConfiguration;
import com.vimal.ticketbooking.catalog.CreateMovieRequest;
import com.vimal.ticketbooking.catalog.CreateScreenRequest;
import com.vimal.ticketbooking.catalog.CreateVenueRequest;
import com.vimal.ticketbooking.catalog.MovieService;
import com.vimal.ticketbooking.catalog.SeatType;
import com.vimal.ticketbooking.catalog.VenueService;
import com.vimal.ticketbooking.show.CreateShowRequest;
import com.vimal.ticketbooking.show.ShowService;
import com.vimal.ticketbooking.user.Role;
import com.vimal.ticketbooking.user.User;
import com.vimal.ticketbooking.user.UserRepository;

// 50 users try to hold the same seat at the same moment. Exactly one may succeed.
//
// Runs against a real PostgreSQL (Testcontainers): the race is between database transactions,
// so mocking the database would hide it. The class is deliberately not @Transactional. The setup
// data has to be committed, or the worker threads, each with its own transaction, couldn't see it.
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class SeatHoldConcurrencyTests {

	private static final int THREADS = 50;

	@Autowired
	private BookingService bookingService;

	@Autowired
	private VenueService venueService;

	@Autowired
	private MovieService movieService;

	@Autowired
	private ShowService showService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private Clock clock;

	@BeforeEach
	void cleanDatabase() {
		jdbcTemplate.execute("TRUNCATE booking_seats, show_seats, bookings, shows, seats, screens, venues, movies, users "
				+ "RESTART IDENTITY CASCADE");
	}

	@Test
	void onlyOneOfManyConcurrentRequestsCanHoldTheSameSeat() throws InterruptedException {
		Long showId = createShowTomorrow();
		Long seatId = showService.getSeatMap(showId).getFirst().showSeatId();
		List<Long> userIds = createUsers(THREADS);

		AtomicInteger successes = new AtomicInteger();
		AtomicInteger seatUnavailable = new AtomicInteger();
		Queue<Throwable> unexpected = new ConcurrentLinkedQueue<>();

		// Every thread waits at the start line, so all 50 requests fire together.
		CountDownLatch ready = new CountDownLatch(THREADS);
		CountDownLatch start = new CountDownLatch(1);
		ExecutorService executor = Executors.newFixedThreadPool(THREADS);
		try {
			for (Long userId : userIds) {
				executor.submit(() -> {
					ready.countDown();
					try {
						start.await();
						bookingService.holdSeats(userId, showId, List.of(seatId));
						successes.incrementAndGet();
					}
					catch (SeatUnavailableException ex) {
						seatUnavailable.incrementAndGet();
					}
					catch (Throwable ex) {
						unexpected.add(ex);
					}
				});
			}
			ready.await();
			start.countDown();
			executor.shutdown();
			assertThat(executor.awaitTermination(60, TimeUnit.SECONDS)).as("all requests finished").isTrue();
		}
		finally {
			executor.shutdownNow();
		}

		String summary = "successes=%d, seatUnavailable=%d, unexpected=%d %s".formatted(successes.get(),
				seatUnavailable.get(), unexpected.size(), unexpected.stream().map(Throwable::toString).toList());
		assertThat(unexpected).as(summary).isEmpty();
		assertThat(successes.get()).as("threads that held seat %d: %s", seatId, summary).isEqualTo(1);
		assertThat(seatUnavailable.get()).as(summary).isEqualTo(THREADS - 1);
	}

	private Long createShowTomorrow() {
		Long venueId = venueService.createVenue(new CreateVenueRequest("Test Venue", "Delhi", null)).id();
		Long screenId = venueService
			.createScreen(venueId,
					new CreateScreenRequest("Screen 1", List.of(new CreateScreenRequest.Row("A", 10, SeatType.REGULAR))))
			.id();
		Long movieId = movieService.createMovie(new CreateMovieRequest("Test Movie", null, "Hindi", 120, null)).id();
		return showService
			.createShow(new CreateShowRequest(movieId, screenId, clock.instant().plus(Duration.ofDays(1)), 20_000L,
					35_000L))
			.id();
	}

	private List<Long> createUsers(int count) {
		List<User> users = IntStream.rangeClosed(1, count)
			.mapToObj(i -> new User("User " + i, "user" + i + "@test.local", "not-a-real-hash", Role.USER))
			.toList();
		return userRepository.saveAll(users).stream().map(User::getId).toList();
	}

}
