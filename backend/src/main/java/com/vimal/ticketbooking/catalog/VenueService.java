package com.vimal.ticketbooking.catalog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.vimal.ticketbooking.common.BadRequestException;
import com.vimal.ticketbooking.common.ConflictException;
import com.vimal.ticketbooking.common.NotFoundException;

@Service
public class VenueService {

	private final VenueRepository venueRepository;

	private final ScreenRepository screenRepository;

	private final SeatRepository seatRepository;

	public VenueService(VenueRepository venueRepository, ScreenRepository screenRepository,
			SeatRepository seatRepository) {
		this.venueRepository = venueRepository;
		this.screenRepository = screenRepository;
		this.seatRepository = seatRepository;
	}

	@Transactional
	public VenueResponse createVenue(CreateVenueRequest request) {
		Venue venue = new Venue(request.name().strip(), request.city().strip(), stripToNull(request.address()));
		return VenueResponse.from(venueRepository.save(venue));
	}

	// Creates the screen and all its seats in one transaction, so a failure leaves nothing behind.
	@Transactional
	public ScreenResponse createScreen(Long venueId, CreateScreenRequest request) {
		Venue venue = venueRepository.findById(venueId)
			.orElseThrow(() -> new NotFoundException("Venue " + venueId + " was not found."));

		String name = request.name().strip();
		if (screenRepository.existsByVenueIdAndName(venueId, name)) {
			throw new ConflictException("Venue " + venueId + " already has a screen named '" + name + "'.");
		}

		Set<String> labels = new HashSet<>();
		for (CreateScreenRequest.Row row : request.rows()) {
			String label = normalizeRowLabel(row.label());
			if (!labels.add(label)) {
				throw new BadRequestException("Row '" + label + "' appears more than once.");
			}
		}

		Screen screen = screenRepository.save(new Screen(venue, name));

		List<Seat> seats = new ArrayList<>();
		for (CreateScreenRequest.Row row : request.rows()) {
			String label = normalizeRowLabel(row.label());
			for (int number = 1; number <= row.seatCount(); number++) {
				seats.add(new Seat(screen, label, number, row.seatType()));
			}
		}
		seatRepository.saveAll(seats);

		return ScreenResponse.from(screen, seats);
	}

	@Transactional(readOnly = true)
	public List<String> listCities() {
		return venueRepository.findDistinctCities();
	}

	// Row labels are stored in upper case, so "c" and "C" are the same row.
	private static String normalizeRowLabel(String label) {
		return label.strip().toUpperCase(Locale.ROOT);
	}

	private static String stripToNull(String value) {
		return StringUtils.hasText(value) ? value.strip() : null;
	}

}
