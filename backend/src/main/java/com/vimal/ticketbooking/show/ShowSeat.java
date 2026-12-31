package com.vimal.ticketbooking.show;

import java.time.Instant;

import com.vimal.ticketbooking.booking.Booking;
import com.vimal.ticketbooking.catalog.Seat;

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

// The state of one seat for one show. The concurrency-safe hold query updates this table.
@Entity
@Table(name = "show_seats")
public class ShowSeat {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "show_id")
	private Show show;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "seat_id")
	private Seat seat;

	private long pricePaise;

	@Enumerated(EnumType.STRING)
	private ShowSeatStatus status;

	// The booking currently holding this seat. Null when the seat is AVAILABLE.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "booking_id")
	private Booking booking;

	// A copy of the booking's expiresAt while the seat is HELD, so the hold query
	// only touches this table.
	private Instant holdExpiresAt;

	protected ShowSeat() {
		// for JPA
	}

	public ShowSeat(Show show, Seat seat, long pricePaise) {
		this.show = show;
		this.seat = seat;
		this.pricePaise = pricePaise;
		this.status = ShowSeatStatus.AVAILABLE;
	}

	public Long getId() {
		return id;
	}

	public Show getShow() {
		return show;
	}

	public Seat getSeat() {
		return seat;
	}

	public long getPricePaise() {
		return pricePaise;
	}

	public ShowSeatStatus getStatus() {
		return status;
	}

	public Booking getBooking() {
		return booking;
	}

	public Instant getHoldExpiresAt() {
		return holdExpiresAt;
	}

	// Holds this seat for a pending booking until expiresAt.
	public void hold(Booking booking, Instant expiresAt) {
		this.status = ShowSeatStatus.HELD;
		this.booking = booking;
		this.holdExpiresAt = expiresAt;
	}

	// The status users should see right now. A hold that has run out counts as AVAILABLE even
	// before the cleanup job releases it, so correctness never depends on the job running on time.
	public static ShowSeatStatus effectiveStatus(ShowSeatStatus status, Instant holdExpiresAt, Instant now) {
		if (status == ShowSeatStatus.HELD && holdExpiresAt != null && holdExpiresAt.isBefore(now)) {
			return ShowSeatStatus.AVAILABLE;
		}
		return status;
	}

}
