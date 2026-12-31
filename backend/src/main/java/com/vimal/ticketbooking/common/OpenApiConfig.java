package com.vimal.ticketbooking.common;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

// Title shown in Swagger UI at /swagger-ui.html, and the "Authorize" button for tokens.
// Controllers that need a token add @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH).
@Configuration
@OpenAPIDefinition(info = @Info(title = "Ticket Booking API", version = "v1",
		description = "Browse shows, hold seats for 10 minutes and book them with a mock payment."))
@SecurityScheme(name = OpenApiConfig.BEARER_AUTH, type = SecuritySchemeType.HTTP, scheme = "bearer",
		bearerFormat = "JWT")
public class OpenApiConfig {

	public static final String BEARER_AUTH = "bearerAuth";

}
