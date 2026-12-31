package com.vimal.ticketbooking.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ScreenRepository extends JpaRepository<Screen, Long> {

	boolean existsByVenueIdAndName(Long venueId, String name);

}
