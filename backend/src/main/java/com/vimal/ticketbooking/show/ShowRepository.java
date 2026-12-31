package com.vimal.ticketbooking.show;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShowRepository extends JpaRepository<Show, Long> {

	// Two time ranges overlap when each one starts before the other ends.
	// Shows that only touch (one ends exactly when the next starts) don't overlap.
	@Query("""
			select count(s) > 0 from Show s
			 where s.screen.id = :screenId
			   and s.startTime < :endTime
			   and :startTime < s.endTime
			""")
	boolean existsOverlapping(@Param("screenId") Long screenId, @Param("startTime") Instant startTime,
			@Param("endTime") Instant endTime);

	// Shows starting in [from, to), optionally filtered by city and movie, earliest first.
	// A null city or movieId means no filter. "to" is never null: the PostgreSQL driver sends
	// timestamps without a type, so PostgreSQL can't work out the type of ":to is null".
	//
	// JOIN FETCH loads each show's movie, screen and venue in the same query. Without it,
	// Hibernate ran one more query per show to load its movie (the N+1 problem): 25 queries for
	// 20 shows instead of 1. The count query can't use JOIN FETCH, so it is written separately.
	@Query(value = """
			select s from Show s
			  join fetch s.movie m
			  join fetch s.screen sc
			  join fetch sc.venue v
			 where s.startTime >= :from
			   and s.startTime < :to
			   and (:city is null or v.city = :city)
			   and (:movieId is null or m.id = :movieId)
			 order by s.startTime, s.id
			""", countQuery = """
			select count(s) from Show s
			  join s.screen sc
			  join sc.venue v
			 where s.startTime >= :from
			   and s.startTime < :to
			   and (:city is null or v.city = :city)
			   and (:movieId is null or s.movie.id = :movieId)
			""")
	Page<Show> findUpcoming(@Param("from") Instant from, @Param("to") Instant to, @Param("city") String city,
			@Param("movieId") Long movieId, Pageable pageable);

	@Query("""
			select s from Show s
			  join fetch s.movie
			  join fetch s.screen sc
			  join fetch sc.venue
			 where s.id = :id
			""")
	Optional<Show> findWithDetailsById(@Param("id") Long id);

}
