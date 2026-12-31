package com.vimal.ticketbooking.show;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vimal.ticketbooking.common.PageResponse;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

// Public: browsing shows needs no login.
@RestController
@RequestMapping("/api/shows")
public class ShowController {

	private final ShowService showService;

	public ShowController(ShowService showService) {
		this.showService = showService;
	}

	// GET /api/shows?city=Delhi&date=2027-01-10&movieId=1&page=0&size=20
	// date is a calendar day in IST, in yyyy-MM-dd format. Every filter is optional.
	@GetMapping
	public PageResponse<ShowResponse> listShows(@RequestParam(required = false) String city,
			@RequestParam(required = false) LocalDate date, @RequestParam(required = false) Long movieId,
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
		return showService.listShows(city, date, movieId, page, size);
	}

	@GetMapping("/{showId}")
	public ShowResponse getShow(@PathVariable Long showId) {
		return showService.getShow(showId);
	}

	// The seat map: every seat with its price and current status.
	@GetMapping("/{showId}/seats")
	public List<SeatResponse> getSeatMap(@PathVariable Long showId) {
		return showService.getSeatMap(showId);
	}

}
