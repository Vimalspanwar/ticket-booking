package com.vimal.ticketbooking.common;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Code asks this Clock for the current time instead of calling Instant.now(),
// so tests can replace it with a clock they control.
@Configuration
public class ClockConfig {

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

}
