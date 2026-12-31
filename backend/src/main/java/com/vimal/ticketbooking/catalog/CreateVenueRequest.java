package com.vimal.ticketbooking.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateVenueRequest(
		@NotBlank @Size(max = 150) String name,
		@NotBlank @Size(max = 100) String city,
		@Size(max = 300) String address) {
}
