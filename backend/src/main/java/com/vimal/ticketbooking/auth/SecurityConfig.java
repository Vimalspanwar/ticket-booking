package com.vimal.ticketbooking.auth;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			// The token travels in the Authorization header, which browsers never attach on
			// their own, so cross-site request forgery doesn't apply.
			.csrf(AbstractHttpConfigurer::disable)
			// Uses the corsConfigurationSource bean below.
			.cors(Customizer.withDefaults())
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
				// No token: 401. A token without the ADMIN role: 403.
				.requestMatchers("/api/admin/**").hasRole("ADMIN")
				.anyRequest().authenticated())
			// Validates "Authorization: Bearer <token>" with the JwtDecoder bean from JwtConfig.
			.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
		return http.build();
	}

	// Turns the token's "roles": ["ADMIN"] claim into the ROLE_ADMIN authority that hasRole("ADMIN")
	// checks. Without it, Spring only reads the "scope" claim.
	private static JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
		authorities.setAuthoritiesClaimName("roles");
		authorities.setAuthorityPrefix("ROLE_");

		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(authorities);
		return converter;
	}

	// Lets the React app, which runs on another origin, call the API from the browser.
	// CORS is a browser rule: it controls which websites may read responses, not who may call
	// the API, so it doesn't replace authentication.
	@Bean
	CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
		List<String> origins = Arrays.stream(allowedOrigins)
			.filter(StringUtils::hasText)
			// Browsers send the origin without a trailing slash, so "https://x.vercel.app/" would never match.
			.map(origin -> origin.strip().replaceAll("/+$", ""))
			.toList();

		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(origins);
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		// Lets the frontend read the Location header of a 201 response.
		config.setExposedHeaders(List.of("Location"));
		// The token goes in a header, not a cookie, so no credentials mode is needed.
		config.setAllowCredentials(false);
		config.setMaxAge(Duration.ofHours(1));

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}

	// BCrypt is slow on purpose and adds a random salt to every hash.
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
