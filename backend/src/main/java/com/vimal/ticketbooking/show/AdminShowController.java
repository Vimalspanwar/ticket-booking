package com.vimal.ticketbooking.show;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.vimal.ticketbooking.common.OpenApiConfig;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

// /api/admin/** requires the ADMIN role (see SecurityConfig).
@RestController
@RequestMapping("/api/admin/shows")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class AdminShowController {

	private final ShowService showService;

	public AdminShowController(ShowService showService) {
		this.showService = showService;
	}

	// Creates the show and one show_seats row for every seat of the screen.
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ShowResponse createShow(@Valid @RequestBody CreateShowRequest request) {
		return showService.createShow(request);
	}

}
