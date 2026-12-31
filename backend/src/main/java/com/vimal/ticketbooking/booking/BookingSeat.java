package com.vimal.ticketbooking.booking;

import com.vimal.ticketbooking.show.ShowSeat;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Permanent record of which seats a booking had, even after cancel or expiry
// releases them in show_seats.
@Entity
@Table(name = "booking_seats")
public class BookingSeat {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "booking_id")
	private Booking booking;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "show_seat_id")
	private ShowSeat showSeat;

	// The price at the time of booking.
	private long pricePaise;

	protected BookingSeat() {
		// for JPA
	}

	public BookingSeat(Booking booking, ShowSeat showSeat, long pricePaise) {
		this.booking = booking;
		this.showSeat = showSeat;
		this.pricePaise = pricePaise;
	}

	public Long getId() {
		return id;
	}

	public Booking getBooking() {
		return booking;
	}

	public ShowSeat getShowSeat() {
		return showSeat;
	}

	public long getPricePaise() {
		return pricePaise;
	}

}
