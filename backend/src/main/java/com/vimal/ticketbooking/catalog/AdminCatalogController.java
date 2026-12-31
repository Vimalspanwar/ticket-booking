package com.vimal.ticketbooking.catalog;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vimal.ticketbooking.common.OpenApiConfig;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

// Admin endpoints for venues, screens and movies. For now any valid token is accepted;
// Day 5 restricts /api/admin/** to the ADMIN role.
@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class AdminCatalogController {

	private final VenueService venueService;

	private final MovieService movieService;

	public AdminCatalogController(VenueService venueService, MovieService movieService) {
		this.venueService = venueService;
		this.movieService = movieService;
	}

	@PostMapping("/venues")
	@ResponseStatus(HttpStatus.CREATED)
	public VenueResponse createVenue(@Valid @RequestBody CreateVenueRequest request) {
		return venueService.createVenue(request);
	}

	@PostMapping("/venues/{venueId}/screens")
	@ResponseStatus(HttpStatus.CREATED)
	public ScreenResponse createScreen(@PathVariable Long venueId, @Valid @RequestBody CreateScreenRequest request) {
		return venueService.createScreen(venueId, request);
	}

	@PostMapping("/movies")
	@ResponseStatus(HttpStatus.CREATED)
	public MovieResponse createMovie(@Valid @RequestBody CreateMovieRequest request) {
		return movieService.createMovie(request);
	}

}
