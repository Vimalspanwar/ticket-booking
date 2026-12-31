package com.vimal.ticketbooking.booking;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vimal.ticketbooking.common.OpenApiConfig;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookings")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class BookingController {

	private final BookingService bookingService;

	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	// Holds the seats for 10 minutes and creates a PENDING_PAYMENT booking.
	@PostMapping
	public ResponseEntity<BookingResponse> holdSeats(@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody HoldSeatsRequest request) {
		BookingResponse booking = bookingService.holdSeats(Long.valueOf(jwt.getSubject()), request.showId(),
				request.showSeatIds());
		return ResponseEntity.created(URI.create("/api/bookings/" + booking.bookingId())).body(booking);
	}

}
