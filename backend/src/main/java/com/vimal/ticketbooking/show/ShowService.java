package com.vimal.ticketbooking.show;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.vimal.ticketbooking.catalog.Movie;
import com.vimal.ticketbooking.catalog.MovieRepository;
import com.vimal.ticketbooking.catalog.Screen;
import com.vimal.ticketbooking.catalog.ScreenRepository;
import com.vimal.ticketbooking.common.BadRequestException;
import com.vimal.ticketbooking.common.ConflictException;
import com.vimal.ticketbooking.common.NotFoundException;
import com.vimal.ticketbooking.common.PageResponse;

@Service
public class ShowService {

	// Time between shows for cleaning the screen.
	static final Duration CLEANING_GAP = Duration.ofMinutes(15);

	// Users pick dates in Indian time. Times are stored in UTC.
	static final ZoneId IST = ZoneId.of("Asia/Kolkata");

	// Upper bound for the show list when no date is given.
	private static final Instant NO_END = Instant.parse("9999-12-31T00:00:00Z");

	private final ShowRepository showRepository;

	private final ShowSeatRepository showSeatRepository;

	private final MovieRepository movieRepository;

	private final ScreenRepository screenRepository;

	private final Clock clock;

	public ShowService(ShowRepository showRepository, ShowSeatRepository showSeatRepository,
			MovieRepository movieRepository, ScreenRepository screenRepository, Clock clock) {
		this.showRepository = showRepository;
		this.showSeatRepository = showSeatRepository;
		this.movieRepository = movieRepository;
		this.screenRepository = screenRepository;
		this.clock = clock;
	}

	@Transactional
	public ShowResponse createShow(CreateShowRequest request) {
		if (!request.startTime().isAfter(clock.instant())) {
			throw new BadRequestException("startTime must be in the future.");
		}

		Movie movie = movieRepository.findById(request.movieId())
			.orElseThrow(() -> new NotFoundException("Movie " + request.movieId() + " was not found."));
		// Locks the screen row until this transaction ends, so two admins can't create
		// overlapping shows on the same screen at the same moment.
		Screen screen = screenRepository.findByIdForUpdate(request.screenId())
			.orElseThrow(() -> new NotFoundException("Screen " + request.screenId() + " was not found."));

		Instant startTime = request.startTime();
		Instant endTime = startTime.plus(Duration.ofMinutes(movie.getDurationMinutes())).plus(CLEANING_GAP);
		if (showRepository.existsOverlapping(screen.getId(), startTime, endTime)) {
			throw new ConflictException("Screen " + screen.getId() + " already has a show between " + startTime
					+ " and " + endTime + ".");
		}

		Show show = showRepository.save(new Show(movie, screen, startTime, endTime));
		showSeatRepository.createSeatsForShow(show.getId(), screen.getId(), request.regularPricePaise(),
				request.premiumPricePaise());
		return ShowResponse.from(show);
	}

	// Upcoming shows only. "date" is a calendar day in IST, turned into a UTC time range.
	@Transactional(readOnly = true)
	public PageResponse<ShowResponse> listShows(String city, LocalDate date, Long movieId, int page, int size) {
		Instant now = clock.instant();
		Instant from = now;
		Instant to = NO_END;
		if (date != null) {
			Instant dayStart = date.atStartOfDay(IST).toInstant();
			from = dayStart.isAfter(now) ? dayStart : now;
			to = date.plusDays(1).atStartOfDay(IST).toInstant();
		}

		String cityFilter = StringUtils.hasText(city) ? city.strip() : null;
		return PageResponse.from(
				showRepository.findUpcoming(from, to, cityFilter, movieId, PageRequest.of(page, size)),
				ShowResponse::from);
	}

	// Every seat of the show, ordered by row and number, with expired holds shown as AVAILABLE.
	@Transactional(readOnly = true)
	public List<SeatResponse> getSeatMap(Long showId) {
		List<SeatMapRow> rows = showSeatRepository.findSeatMap(showId);
		// Every show has seats, so an empty result means the show doesn't exist.
		if (rows.isEmpty() && !showRepository.existsById(showId)) {
			throw new NotFoundException("Show " + showId + " was not found.");
		}

		Instant now = clock.instant();
		return rows.stream()
			.map(row -> new SeatResponse(row.showSeatId(), row.rowLabel(), row.seatNumber(), row.seatType(),
					row.pricePaise(), ShowSeat.effectiveStatus(row.status(), row.holdExpiresAt(), now)))
			.toList();
	}

	@Transactional(readOnly = true)
	public ShowResponse getShow(Long showId) {
		return showRepository.findWithDetailsById(showId)
			.map(ShowResponse::from)
			.orElseThrow(() -> new NotFoundException("Show " + showId + " was not found."));
	}

}
