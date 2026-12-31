package com.vimal.ticketbooking.show;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import com.vimal.ticketbooking.catalog.Movie;
import com.vimal.ticketbooking.catalog.Screen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Without @Table this would map to "show", not "shows".
@Entity
@Table(name = "shows")
public class Show {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "movie_id")
	private Movie movie;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "screen_id")
	private Screen screen;

	private Instant startTime;

	// Start + movie duration + cleaning gap.
	private Instant endTime;

	@CreationTimestamp
	@Column(updatable = false)
	private Instant createdAt;

	protected Show() {
		// for JPA
	}

	public Show(Movie movie, Screen screen, Instant startTime, Instant endTime) {
		this.movie = movie;
		this.screen = screen;
		this.startTime = startTime;
		this.endTime = endTime;
	}

	public Long getId() {
		return id;
	}

	public Movie getMovie() {
		return movie;
	}

	public Screen getScreen() {
		return screen;
	}

	public Instant getStartTime() {
		return startTime;
	}

	public Instant getEndTime() {
		return endTime;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
