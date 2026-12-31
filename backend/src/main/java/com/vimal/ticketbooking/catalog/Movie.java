package com.vimal.ticketbooking.catalog;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "movies")
public class Movie {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String title;

	// Optional. A TEXT column, so there is no length limit.
	private String description;

	private String language;

	private int durationMinutes;

	// Optional.
	private String posterUrl;

	@CreationTimestamp
	@Column(updatable = false)
	private Instant createdAt;

	protected Movie() {
		// for JPA
	}

	public Movie(String title, String description, String language, int durationMinutes, String posterUrl) {
		this.title = title;
		this.description = description;
		this.language = language;
		this.durationMinutes = durationMinutes;
		this.posterUrl = posterUrl;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public String getLanguage() {
		return language;
	}

	public int getDurationMinutes() {
		return durationMinutes;
	}

	public String getPosterUrl() {
		return posterUrl;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
