package com.vimal.ticketbooking.catalog;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface ScreenRepository extends JpaRepository<Screen, Long> {

	boolean existsByVenueIdAndName(Long venueId, String name);

	// SELECT ... FOR UPDATE: a second transaction asking for the same screen waits until the
	// first one commits. Used so two overlapping shows can't both pass the overlap check.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select s from Screen s join fetch s.venue where s.id = :id")
	Optional<Screen> findByIdForUpdate(@Param("id") Long id);

}
