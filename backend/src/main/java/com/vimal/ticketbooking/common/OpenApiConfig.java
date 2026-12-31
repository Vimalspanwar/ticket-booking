package com.vimal.ticketbooking.common;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

// Title shown in Swagger UI at /swagger-ui.html.
@Configuration
@OpenAPIDefinition(info = @Info(title = "Ticket Booking API", version = "v1",
		description = "Browse shows, hold seats for 10 minutes and book them with a mock payment."))
public class OpenApiConfig {
}
