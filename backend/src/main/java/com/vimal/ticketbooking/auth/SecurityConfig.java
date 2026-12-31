package com.vimal.ticketbooking.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			// The token travels in the Authorization header, which browsers never attach on
			// their own, so cross-site request forgery doesn't apply.
			.csrf(AbstractHttpConfigurer::disable)
			// No HTTP session: every request proves who it is with its token.
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/api/auth/**").permitAll()
				.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
				.requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/cities", "/api/shows/**").permitAll()
				// Spring Boot forwards unhandled errors to /error. Without this, a public
				// endpoint that fails would answer 401 instead of the real error.
				.requestMatchers("/error").permitAll()
				.anyRequest().authenticated())
			// Validates "Authorization: Bearer <token>" with the JwtDecoder bean from JwtConfig.
			.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
		return http.build();
	}

	// BCrypt is slow on purpose and adds a random salt to every hash.
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
