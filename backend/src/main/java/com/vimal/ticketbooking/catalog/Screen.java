package com.vimal.ticketbooking.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "screens")
public class Screen {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "venue_id")
	private Venue venue;

	// Unique within a venue, for example "Screen 1".
	private String name;

	protected Screen() {
		// for JPA
	}

	public Screen(Venue venue, String name) {
		this.venue = venue;
		this.name = name;
	}

	public Long getId() {
		return id;
	}

	public Venue getVenue() {
		return venue;
	}

	public String getName() {
		return name;
	}

}
