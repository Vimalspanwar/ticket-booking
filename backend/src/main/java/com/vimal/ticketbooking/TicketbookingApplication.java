package com.vimal.ticketbooking;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TicketbookingApplication {

	public static void main(String[] args) {
		// The app works in UTC and converts to IST only for display.
		// This also stops the PostgreSQL driver from sending the JVM's local zone on
		// Windows ("Asia/Calcutta"), which PostgreSQL 18 rejects at connect time.
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(TicketbookingApplication.class, args);
	}

}
