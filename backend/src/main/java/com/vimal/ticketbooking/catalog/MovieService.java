package com.vimal.ticketbooking.catalog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MovieService {

	private final MovieRepository movieRepository;

	public MovieService(MovieRepository movieRepository) {
		this.movieRepository = movieRepository;
	}

	@Transactional
	public MovieResponse createMovie(CreateMovieRequest request) {
		Movie movie = new Movie(request.title().strip(), stripToNull(request.description()),
				request.language().strip(), request.durationMinutes(), stripToNull(request.posterUrl()));
		return MovieResponse.from(movieRepository.save(movie));
	}

	private static String stripToNull(String value) {
		return StringUtils.hasText(value) ? value.strip() : null;
	}

}
