package com.vimal.ticketbooking.booking;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import com.vimal.ticketbooking.show.Show;
import com.vimal.ticketbooking.user.User;

import jakarta.persistence.Column;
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

@Entity
@Table(name = "bookings")
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "show_id")
	private Show show;

	@Enumerated(EnumType.STRING)
	private BookingStatus status;

	// Money is stored as whole paise, never as a floating-point number.
	private long totalPaise;

	// End of the 10-minute seat hold.
	private Instant expiresAt;

	// Set by the mock payment on confirm.
	private String paymentReference;

	@CreationTimestamp
	@Column(updatable = false)
	private Instant createdAt;

	private Instant confirmedAt;

	private Instant cancelledAt;

	protected Booking() {
		// for JPA
	}

	public Booking(User user, Show show, long totalPaise, Instant expiresAt) {
		this.user = user;
		this.show = show;
		this.totalPaise = totalPaise;
		this.expiresAt = expiresAt;
		this.status = BookingStatus.PENDING_PAYMENT;
	}

	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public Show getShow() {
		return show;
	}

	public BookingStatus getStatus() {
		return status;
	}

	public long getTotalPaise() {
		return totalPaise;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public String getPaymentReference() {
		return paymentReference;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getConfirmedAt() {
		return confirmedAt;
	}

	public Instant getCancelledAt() {
		return cancelledAt;
	}

}
