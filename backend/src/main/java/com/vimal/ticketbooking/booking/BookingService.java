package com.vimal.ticketbooking.booking;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vimal.ticketbooking.common.BadRequestException;
import com.vimal.ticketbooking.common.ConflictException;
import com.vimal.ticketbooking.common.NotFoundException;
import com.vimal.ticketbooking.show.Show;
import com.vimal.ticketbooking.show.ShowRepository;
import com.vimal.ticketbooking.show.ShowSeat;
import com.vimal.ticketbooking.show.ShowSeatRepository;
import com.vimal.ticketbooking.show.ShowSeatStatus;
import com.vimal.ticketbooking.user.User;
import com.vimal.ticketbooking.user.UserRepository;

@Service
public class BookingService {

	static final int MAX_SEATS_PER_BOOKING = 10;

	static final Duration HOLD_DURATION = Duration.ofMinutes(10);

	private final BookingRepository bookingRepository;

	private final BookingSeatRepository bookingSeatRepository;

	private final ShowRepository showRepository;

	private final ShowSeatRepository showSeatRepository;

	private final UserRepository userRepository;

	private final Clock clock;

	public BookingService(BookingRepository bookingRepository, BookingSeatRepository bookingSeatRepository,
			ShowRepository showRepository, ShowSeatRepository showSeatRepository, UserRepository userRepository,
			Clock clock) {
		this.bookingRepository = bookingRepository;
		this.bookingSeatRepository = bookingSeatRepository;
		this.showRepository = showRepository;
		this.showSeatRepository = showSeatRepository;
		this.userRepository = userRepository;
		this.clock = clock;
	}

	// NAIVE VERSION (Day 8): check in Java, then update. This has a race condition.
	// Two requests can both read a seat as AVAILABLE before either one saves its hold, and then
	// both "succeed". SeatHoldConcurrencyTests shows it. Day 9 replaces the check-then-act with
	// one conditional UPDATE in the database.
	@Transactional
	public BookingResponse holdSeats(Long userId, Long showId, List<Long> showSeatIds) {
		Set<Long> requestedIds = new LinkedHashSet<>(showSeatIds);
		if (requestedIds.isEmpty() || requestedIds.size() > MAX_SEATS_PER_BOOKING) {
			throw new BadRequestException("Choose between 1 and " + MAX_SEATS_PER_BOOKING + " seats.");
		}
		if (requestedIds.size() != showSeatIds.size()) {
			throw new BadRequestException("The same seat was selected more than once.");
		}

		Show show = showRepository.findById(showId)
			.orElseThrow(() -> new NotFoundException("Show " + showId + " was not found."));
		Instant now = clock.instant();
		if (!show.getStartTime().isAfter(now)) {
			throw new ConflictException("This show has already started.");
		}

		List<ShowSeat> seats = showSeatRepository.findAllForShow(showId, requestedIds);
		if (seats.size() != requestedIds.size()) {
			throw new BadRequestException("One or more seats don't belong to show " + showId + ".");
		}

		// Check...
		for (ShowSeat seat : seats) {
			if (ShowSeat.effectiveStatus(seat.getStatus(), seat.getHoldExpiresAt(), now) != ShowSeatStatus.AVAILABLE) {
				throw new SeatUnavailableException();
			}
		}

		// ...then act. Another transaction may have taken the seats in between.
		long totalPaise = seats.stream().mapToLong(ShowSeat::getPricePaise).sum();
		Instant expiresAt = now.plus(HOLD_DURATION);
		User user = userRepository.getReferenceById(userId);
		Booking booking = bookingRepository.save(new Booking(user, show, totalPaise, expiresAt));
		for (ShowSeat seat : seats) {
			seat.hold(booking, expiresAt);
			bookingSeatRepository.save(new BookingSeat(booking, seat, seat.getPricePaise()));
		}

		return toResponse(booking, seats);
	}

	private static BookingResponse toResponse(Booking booking, List<ShowSeat> seats) {
		List<BookingResponse.BookedSeat> bookedSeats = seats.stream()
			.map(seat -> new BookingResponse.BookedSeat(seat.getSeat().getRowLabel(), seat.getSeat().getSeatNumber(),
					seat.getPricePaise()))
			.toList();
		return new BookingResponse(booking.getId(), booking.getStatus(), booking.getExpiresAt(),
				booking.getTotalPaise(), bookedSeats);
	}

}
