package com.vimal.ticketbooking.show;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

	// The whole seat map in one query: show_seats joined to seats, selecting only the columns
	// the response needs.
	@Query("""
			select new com.vimal.ticketbooking.show.SeatMapRow(
			       ss.id, s.rowLabel, s.seatNumber, s.seatType, ss.pricePaise, ss.status, ss.holdExpiresAt)
			  from ShowSeat ss
			  join ss.seat s
			 where ss.show.id = :showId
			 order by s.rowLabel, s.seatNumber
			""")
	List<SeatMapRow> findSeatMap(@Param("showId") Long showId);

	// Copies every seat of the screen into show_seats with one statement, instead of one
	// INSERT per seat. Returns the number of rows inserted.
	@Modifying(flushAutomatically = true)
	@Query(value = """
			INSERT INTO show_seats (show_id, seat_id, price_paise, status)
			SELECT :showId, s.id,
			       CASE s.seat_type WHEN 'PREMIUM' THEN :premiumPricePaise ELSE :regularPricePaise END,
			       'AVAILABLE'
			  FROM seats s
			 WHERE s.screen_id = :screenId
			""", nativeQuery = true)
	int createSeatsForShow(@Param("showId") Long showId, @Param("screenId") Long screenId,
			@Param("regularPricePaise") long regularPricePaise, @Param("premiumPricePaise") long premiumPricePaise);

}
