package com.vimal.ticketbooking.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// A physical seat in a screen. Whether it is free depends on the show, see ShowSeat.
@Entity
@Table(name = "seats")
public class Seat {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "screen_id")
	private Screen screen;

	// For example "C".
	private String rowLabel;

	// Starts at 1 in each row.
	private int seatNumber;

	@Enumerated(EnumType.STRING)
	private SeatType seatType;

	protected Seat() {
		// for JPA
	}

	public Seat(Screen screen, String rowLabel, int seatNumber, SeatType seatType) {
		this.screen = screen;
		this.rowLabel = rowLabel;
		this.seatNumber = seatNumber;
		this.seatType = seatType;
	}

	public Long getId() {
		return id;
	}

	public Screen getScreen() {
		return screen;
	}

	public String getRowLabel() {
		return rowLabel;
	}

	public int getSeatNumber() {
		return seatNumber;
	}

	public SeatType getSeatType() {
		return seatType;
	}

}
