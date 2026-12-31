package com.vimal.ticketbooking.catalog;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cities")
public class CityController {

	private final VenueService venueService;

	public CityController(VenueService venueService) {
		this.venueService = venueService;
	}

	// Cities that have at least one venue, in alphabetical order.
	@GetMapping
	public List<String> listCities() {
		return venueService.listCities();
	}

}
